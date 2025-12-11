/* global axios */
// DOM Elements
const adminLoginForm = document.getElementById("admin-login-form");
const adminLoginError = document.getElementById("admin-login-error");

// API Configuration
const API_BASE_URL = "http://localhost:8080";

// 配置axios默认设置
axios.defaults.headers.post['Content-Type'] = 'application/json';

// Show error message
function showError(element, message) {
    element.textContent = message;
    element.classList.add("show");
}

// Clear error message
function clearError(element) {
    element.textContent = "";
    element.classList.remove("show");
}

// Admin Login Form Handler
adminLoginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    clearError(adminLoginError);

    const username = document.getElementById("admin-username").value.trim();
    const password = document.getElementById("admin-password").value;

    if (!username || !password) {
        showError(adminLoginError, "请填写所有字段");
        return;
    }

    try {
        const response = await axios.post(`${API_BASE_URL}/admin/login`, {
            username: username,
            password: password
        });

        const data = response.data;
        console.log("Admin login response:", data);

        if (data.code === 1) {
            // 检查是否是管理员
            const responseData = data.data;
            if (responseData && responseData.role && responseData.role === 'admin') {
                // 保存管理员token
                localStorage.setItem("adminToken", responseData.token);
                localStorage.setItem("adminUsername", username);
                localStorage.setItem("role", responseData.role);
                
                alert("登录成功！");
                // 跳转到管理后台
                window.location.href = "index.html"; // Vue管理端
            } else {
                showError(adminLoginError, "您不是管理员，无法访问后台");
            }
        } else {
            showError(adminLoginError, data.msg || "登录失败，请检查用户名和密码");
        }
    } catch (error) {
        console.error("Admin login error:", error);
        if (error.response) {
            const data = error.response.data;
            if (data.code === 0) {
                showError(adminLoginError, data.msg || "登录失败");
            } else {
                showError(adminLoginError, "登录失败，请稍后重试");
            }
        } else if (error.request) {
            showError(adminLoginError, "网络错误，无法连接到服务器");
        } else {
            showError(adminLoginError, "登录过程中发生错误");
        }
    }
});

// 检查是否已登录
window.addEventListener("load", () => {
    const token = localStorage.getItem("adminToken");
    const role = localStorage.getItem("role");
    if (token && role === 'admin') {
        // 已登录，跳转到管理后台
        window.location.href = "index.html";
    }
});
