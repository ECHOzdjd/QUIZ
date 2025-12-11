# Quiz系统 Ubuntu 18.04 部署检查清单

## 📋 部署前准备

### ✅ 环境检查
- [ ] Ubuntu 18.04 虚拟机已安装并运行
- [ ] 虚拟机网络配置正确（可以从Windows访问）
- [ ] 虚拟机至少2GB内存，20GB硬盘空间
- [ ] 已安装SSH服务（方便文件传输）

### ✅ 网络配置
```bash
# 查看IP地址
ip addr show

# 测试网络连通性
ping -c 4 google.com

# 从Windows测试连接
# 在Windows PowerShell执行:
ping 192.168.56.101  # 替换为实际IP
```

---

## 🔧 安装步骤

### 1️⃣ 系统更新与依赖安装
```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y openjdk-17-jdk maven mysql-server nginx nodejs npm wget curl vim git
```

**验证安装**:
```bash
java -version      # 应显示 17.x.x
mvn -version       # 应显示 Maven 3.x
node -v            # 应显示 v16.x
mysql --version    # 应显示 8.0.x
nginx -v           # 应显示 1.14.x
```

### 2️⃣ MySQL数据库配置
```bash
# 启动MySQL
sudo systemctl start mysql
sudo systemctl enable mysql

# 安全配置
sudo mysql_secure_installation
# root密码设置为: wywywy678

# 导入数据库（从Windows传输SQL文件后）
mysql -u root -p quiz_db < ~/quiz_db_full.sql

# 验证
mysql -u root -p quiz_db -e "SELECT COUNT(*) FROM user;"
mysql -u root -p quiz_db -e "SELECT COUNT(*) FROM question;"
```

### 3️⃣ 传输项目文件
**方法1: SCP传输（推荐）**
```powershell
# 在Windows PowerShell中执行

# 传输后端
scp -r D:\QUIZ\backend ubuntu@192.168.56.101:/tmp/

# 传输Vue前端构建产物
scp -r D:\QUIZ\dist ubuntu@192.168.56.101:/tmp/quiz-admin

# 传输用户端静态文件
scp D:\QUIZ\public\*.html ubuntu@192.168.56.101:/tmp/quiz-user/
scp D:\QUIZ\public\*.css ubuntu@192.168.56.101:/tmp/quiz-user/
scp D:\QUIZ\public\*.js ubuntu@192.168.56.101:/tmp/quiz-user/

# 传输Nginx配置
scp D:\QUIZ\nginx-ubuntu.conf ubuntu@192.168.56.101:/tmp/
```

### 4️⃣ 后端部署
```bash
# 移动后端到部署目录
sudo mkdir -p /opt/quiz
sudo mv /tmp/backend /opt/quiz/
sudo chown -R $USER:$USER /opt/quiz

# 修改数据库配置
cd /opt/quiz/backend
vim src/main/resources/application.yml
# 修改密码为: wywywy678

# 构建JAR包
mvn clean package -DskipTests

# 创建systemd服务
sudo vim /etc/systemd/system/quiz-backend.service
```

**服务配置**（复制以下内容）:
```ini
[Unit]
Description=Quiz Backend Service
After=mysql.service

[Service]
Type=simple
User=ubuntu
WorkingDirectory=/opt/quiz/backend
ExecStart=/usr/bin/java -jar /opt/quiz/backend/target/quiz-backend-1.0.0.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

**启动服务**:
```bash
sudo systemctl daemon-reload
sudo systemctl start quiz-backend
sudo systemctl enable quiz-backend
sudo systemctl status quiz-backend
```

### 5️⃣ 前端部署
```bash
# 创建前端目录
sudo mkdir -p /var/www/quiz-admin
sudo mkdir -p /var/www/quiz-user

# 移动文件
sudo mv /tmp/quiz-admin/* /var/www/quiz-admin/
sudo mv /tmp/quiz-user/* /var/www/quiz-user/

# 设置权限
sudo chown -R www-data:www-data /var/www/quiz-admin
sudo chown -R www-data:www-data /var/www/quiz-user
sudo chmod -R 755 /var/www/quiz-admin
sudo chmod -R 755 /var/www/quiz-user

# 验证文件
ls -la /var/www/quiz-admin/
ls -la /var/www/quiz-user/
```

### 6️⃣ Nginx配置
```bash
# 复制配置文件
sudo cp /tmp/nginx-ubuntu.conf /etc/nginx/sites-available/quiz

# 启用站点
sudo ln -s /etc/nginx/sites-available/quiz /etc/nginx/sites-enabled/

# 删除默认站点
sudo rm /etc/nginx/sites-enabled/default

# 测试配置
sudo nginx -t

# 重启Nginx
sudo systemctl restart nginx
sudo systemctl enable nginx
sudo systemctl status nginx
```

---

## ✅ 部署验证

### 1️⃣ 服务状态检查
```bash
# 检查所有服务
sudo systemctl status mysql
sudo systemctl status quiz-backend
sudo systemctl status nginx

# 检查端口监听
sudo netstat -tlnp | grep -E '(80|8080|3306)'
# 应该看到:
# - 80端口: nginx
# - 8080端口: java
# - 3306端口: mysqld
```

### 2️⃣ 后端API测试
```bash
# 测试登录接口（通过Nginx反向代理）
curl -X POST http://localhost/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 应返回包含token的JSON
```

### 3️⃣ 前端文件测试
```bash
# 测试用户端
curl -I http://localhost/user/login.html

# 测试管理端
curl -I http://localhost/admin/

# 两者都应返回 200 OK
```

### 4️⃣ 浏览器访问测试
在Windows或其他设备浏览器中访问（替换为实际IP）:

- **用户登录**: http://192.168.56.101/user/login.html
- **管理员登录**: http://192.168.56.101/admin/
- **首页**: http://192.168.56.101/

**测试账号**:
- 管理员: `admin` / `admin123`
- 普通用户: `user1` / `123456`

### 5️⃣ 功能测试
- [ ] 用户注册功能正常
- [ ] 用户登录成功并跳转到答题页面
- [ ] 管理员登录成功并进入后台
- [ ] 用户管理CRUD操作正常
- [ ] 题目管理CRUD操作正常
- [ ] 答题功能正常，能提交答案

---

## 🔍 故障排查

### 问题1: 后端无法启动
```bash
# 查看日志
sudo journalctl -u quiz-backend -n 50

# 常见原因:
# 1. MySQL未启动或密码错误
# 2. 8080端口被占用
# 3. JAR文件路径错误

# 解决方案:
sudo systemctl status mysql
sudo netstat -tlnp | grep 8080
ls -l /opt/quiz/backend/target/*.jar
```

### 问题2: Nginx 502错误
```bash
# 检查后端是否运行
curl http://localhost:8080/login

# 查看Nginx错误日志
sudo tail -f /var/log/nginx/quiz_error.log

# 检查反向代理配置
sudo nginx -t
cat /etc/nginx/sites-available/quiz | grep proxy_pass
```

### 问题3: 前端无法访问后端
```bash
# 检查前端API配置
# src/utils/request.js 中 baseURL 应该是 '/api'

# 测试Nginx反向代理
curl http://localhost/api/login

# 查看浏览器开发者工具Network标签
# 确认请求URL是 http://IP/api/login
```

### 问题4: CORS跨域错误
```bash
# 确保后端已删除CORS配置
# 检查 WebConfig.java 是否注释了addCorsMappings

# 确认Nginx配置中有CORS头
grep -A 5 "Access-Control-Allow-Origin" /etc/nginx/sites-available/quiz
```

---

## 📊 日志查看

### 实时日志监控
```bash
# 后端日志
sudo journalctl -u quiz-backend -f

# Nginx访问日志
sudo tail -f /var/log/nginx/quiz_access.log

# Nginx错误日志
sudo tail -f /var/log/nginx/quiz_error.log

# MySQL错误日志
sudo tail -f /var/log/mysql/error.log
```

### 历史日志查询
```bash
# 查看后端最近100行日志
sudo journalctl -u quiz-backend -n 100

# 查看今天的日志
sudo journalctl -u quiz-backend --since today

# 查看特定时间段
sudo journalctl -u quiz-backend --since "2025-12-11 20:00:00" --until "2025-12-11 21:00:00"
```

---

## 🔄 常用命令

### 服务管理
```bash
# 重启服务
sudo systemctl restart quiz-backend
sudo systemctl restart nginx
sudo systemctl restart mysql

# 停止服务
sudo systemctl stop quiz-backend

# 查看服务状态
sudo systemctl status quiz-backend
```

### 配置更新
```bash
# 更新后端配置后
cd /opt/quiz/backend
mvn clean package -DskipTests
sudo systemctl restart quiz-backend

# 更新Nginx配置后
sudo nginx -t
sudo systemctl reload nginx

# 更新前端文件后
sudo cp -r /tmp/new-frontend/* /var/www/quiz-admin/
sudo systemctl reload nginx
```

---

## 🎯 部署完成确认

完成以下所有项表示部署成功:

- [ ] MySQL服务运行正常，数据导入成功
- [ ] 后端服务运行在8080端口，状态为active
- [ ] Nginx运行在80端口，配置测试通过
- [ ] 可以通过浏览器访问用户登录页面
- [ ] 可以通过浏览器访问管理员登录页面
- [ ] 用户可以成功登录并答题
- [ ] 管理员可以成功登录并管理数据
- [ ] API请求正常，没有CORS错误
- [ ] 所有功能测试通过

---

## 📞 获取帮助

如果遇到问题，请收集以下信息:

1. **服务状态**:
   ```bash
   sudo systemctl status quiz-backend
   sudo systemctl status nginx
   ```

2. **错误日志**:
   ```bash
   sudo journalctl -u quiz-backend -n 50
   sudo tail -50 /var/log/nginx/quiz_error.log
   ```

3. **网络测试**:
   ```bash
   curl -v http://localhost/api/login
   ```

4. **浏览器信息**:
   - F12开发者工具 -> Console标签的错误信息
   - Network标签的请求详情

---

**部署文档**: 详见 `DEPLOYMENT.md`  
**Nginx配置**: 详见 `nginx-ubuntu.conf`  
**最后更新**: 2025-12-11
