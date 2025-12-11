/* global axios */
// DOM Elements
const loginScreen = document.getElementById("login-screen");
const registerScreen = document.getElementById("register-screen");

const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");

const showRegisterLink = document.getElementById("show-register");
const showLoginLink = document.getElementById("show-login");

const loginError = document.getElementById("login-error");
const registerError = document.getElementById("register-error");
const registerSuccess = document.getElementById("register-success");

// API Configuration
const API_BASE_URL = "http://localhost:8080"; // 修改为你的后端API地址

// 配置axios默认设置
axios.defaults.headers.post['Content-Type'] = 'application/json';

// Switch between login and register screens
showRegisterLink.addEventListener("click", (e) => {
    e.preventDefault();
    loginScreen.classList.remove("active");
    registerScreen.classList.add("active");
    clearMessages();
});

showLoginLink.addEventListener("click", (e) => {
    e.preventDefault();
    registerScreen.classList.remove("active");
    loginScreen.classList.add("active");
    clearMessages();
});

// Clear all error/success messages
function clearMessages() {
    loginError.classList.remove("show");
    registerError.classList.remove("show");
    registerSuccess.classList.remove("show");
    loginError.textContent = "";
    registerError.textContent = "";
    registerSuccess.textContent = "";
}

// Show error message
function showError(element, message) {
    element.textContent = message;
    element.classList.add("show");
}

// Show success message
function showSuccess(element, message) {
    element.textContent = message;
    element.classList.add("show");
}

// Login Form Handler
loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    clearMessages();

    const username = document.getElementById("login-username").value.trim();
    const password = document.getElementById("login-password").value;

    // Basic validation
    if (!username || !password) {
        showError(loginError, "请填写所有字段");
        return;
    }

    try {
        // 使用axios调用后端登录接口
        const response = await axios.post(`${API_BASE_URL}/login`, {
            username: username,
            password: password
        });

        const data = response.data;
        console.log("Login response:", data);

        // 根据后端返回的code判断登录是否成功
        if (data.code === 1) {
            // 登录成功，保存token到localStorage
            localStorage.setItem("token", data.data);
            localStorage.setItem("username", username);
            
            // 跳转到quiz页面
            alert("登录成功！");
            window.location.href = "quiz.html"; // 或者 index.html，根据你的quiz页面文件名
        } else {
            // 登录失败，显示错误信息
            showError(loginError, data.msg || "登录失败，请检查用户名和密码");
        }
    } catch (error) {
        console.error("Login error:", error);
        if (error.response) {
            // 服务器返回了错误响应
            const data = error.response.data;
            if (data.code === 0) {
                showError(loginError, data.msg || "登录失败");
            } else {
                showError(loginError, "登录失败，请稍后重试");
            }
        } else if (error.request) {
            // 请求已发出但没有收到响应
            showError(loginError, "网络错误，无法连接到服务器");
        } else {
            // 其他错误
            showError(loginError, "登录过程中发生错误");
        }
    }
});

// Register Form Handler
registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    clearMessages();

    const username = document.getElementById("register-username").value.trim();
    const password = document.getElementById("register-password").value;
    const confirmPassword = document.getElementById("register-confirm-password").value;

    // Basic validation
    if (!username || !password || !confirmPassword) {
        showError(registerError, "请填写所有字段");
        return;
    }

    if (username.length < 3) {
        showError(registerError, "用户名至少需要3个字符");
        return;
    }

    if (password.length < 6) {
        showError(registerError, "密码至少需要6个字符");
        return;
    }

    if (password !== confirmPassword) {
        showError(registerError, "两次输入的密码不一致");
        return;
    }

    try {
        // 使用axios调用后端注册接口
        const response = await axios.post(`${API_BASE_URL}/register`, {
            username: username,
            password: password
        });

        const data = response.data;
        console.log("Register response:", data);

        // 根据后端返回的code判断注册是否成功
        if (data.code === 1) {
            showSuccess(registerSuccess, "注册成功！2秒后跳转到登录页面...");
            registerForm.reset();
            
            // 2秒后切换到登录页面
            setTimeout(() => {
                registerScreen.classList.remove("active");
                loginScreen.classList.add("active");
                clearMessages();
            }, 2000);
        } else {
            showError(registerError, data.msg || "注册失败，请重试");
        }
    } catch (error) {
        console.error("Registration error:", error);
        if (error.response) {
            const data = error.response.data;
            if (data.code === 0) {
                showError(registerError, data.msg || "注册失败");
            } else {
                showError(registerError, "注册失败，请稍后重试");
            }
        } else if (error.request) {
            showError(registerError, "网络错误，无法连接到服务器");
        } else {
            showError(registerError, "注册过程中发生错误");
        }
    }
});

// Check if user is already logged in
window.addEventListener("load", () => {
    const token = localStorage.getItem("token");
    if (token) {
        // Optionally verify token with backend
        // For now, just redirect if token exists
        // window.location.href = "index.html";
    }
});
