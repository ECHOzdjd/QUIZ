# Quiz系统部署文档 - Ubuntu 18.04 + Nginx 反向代理

## 系统架构
- **管理端前端**: Vue 静态文件 → Nginx (端口 80)
- **用户端前端**: HTML 静态文件 → Nginx (端口 80)
- **后端服务**: Java Spring Boot (端口 8080，由Nginx反向代理)
- **数据库**: MySQL 8.0
- **Web服务器**: Nginx（反向代理 + 静态资源服务 + 跨域处理）

**部署架构**:
```
客户端请求 → Nginx (80/443)
              ├─ /admin/* → 管理端静态文件 (/var/www/quiz-admin)
              ├─ /user/*  → 用户端静态文件 (/var/www/quiz-user)
              └─ /api/*   → 反向代理到 Spring Boot (localhost:8080)
```

---

## 一、Ubuntu 18.04 环境准备

### 1.1 更新系统
```bash
# 更新系统包
sudo apt update
sudo apt upgrade -y

# 安装必要工具
sudo apt install -y wget curl vim git unzip
```

### 1.2 安装Java 17环境
```bash
# 安装OpenJDK 17
sudo apt install -y openjdk-17-jdk

# 验证安装
java -version
# 应显示: openjdk version "17.x.x"

# 设置环境变量（可选）
echo 'export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64' >> ~/.bashrc
source ~/.bashrc
```

### 1.3 安装Maven（构建工具）
```bash
# 安装Maven
sudo apt install -y maven

# 验证安装
mvn -version
```

### 1.4 安装MySQL 8.0数据库
```bash
# 安装MySQL
sudo apt install -y mysql-server

# 启动MySQL服务
sudo systemctl start mysql
sudo systemctl enable mysql

# 配置MySQL（设置root密码）
sudo mysql_secure_installation
# 按提示设置:
# - 设置root密码 (建议: wywywy678)
# - 移除匿名用户: Y
# - 禁止root远程登录: N (如需远程访问选N)
# - 移除测试数据库: Y
# - 重新加载权限表: Y

# 登录MySQL测试
sudo mysql -u root -p
```

### 1.5 安装Nginx
```bash
# 安装Nginx
sudo apt install -y nginx

# 启动Nginx
sudo systemctl start nginx
sudo systemctl enable nginx

# 验证Nginx运行
sudo systemctl status nginx
curl http://localhost
# 应该看到 "Welcome to nginx!" 页面
```

### 1.6 安装Node.js和npm（构建Vue前端）
```bash
# 安装Node.js 16.x LTS
curl -fsSL https://deb.nodesource.com/setup_16.x | sudo -E bash -
sudo apt install -y nodejs

# 验证安装
node -v   # v16.x.x
npm -v    # 8.x.x
```

---

## 二、数据库迁移与配置

### 2.1 从Windows导出数据库
**在Windows PowerShell中执行**:
```powershell
# 导出quiz_db数据库
mysqldump -u root -pwywywy678 quiz_db > D:\QUIZ\backend\quiz_db_backup.sql

# 或者只导出表结构和数据（推荐）
mysqldump -u root -pwywywy678 --databases quiz_db > D:\QUIZ\backend\quiz_db_full.sql
```

### 2.2 传输SQL文件到Ubuntu
**方法1: 使用SCP（推荐）**
```bash
# 在Windows PowerShell中执行（假设Ubuntu IP为192.168.56.101）
scp D:\QUIZ\backend\quiz_db_full.sql ubuntu@192.168.56.101:~/
```

**方法2: 使用共享文件夹**
- VirtualBox中设置共享文件夹
- 在Ubuntu中挂载并复制文件

**方法3: 使用U盘或直接复制**

### 2.3 在Ubuntu中导入数据库
```bash
# 登录MySQL
sudo mysql -u root -p

# 在MySQL中创建数据库（如果还没有）
CREATE DATABASE quiz_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 创建专用数据库用户（推荐）
CREATE USER 'quizuser'@'localhost' IDENTIFIED BY 'wywywy678';
GRANT ALL PRIVILEGES ON quiz_db.* TO 'quizuser'@'localhost';
FLUSH PRIVILEGES;
EXIT;

# 导入数据库
mysql -u root -p quiz_db < ~/quiz_db_full.sql
# 或者
mysql -u root -p < ~/quiz_db_full.sql

# 验证导入
mysql -u root -p quiz_db -e "SHOW TABLES;"
mysql -u root -p quiz_db -e "SELECT COUNT(*) FROM user;"
mysql -u root -p quiz_db -e "SELECT COUNT(*) FROM question;"
```

### 2.4 验证数据
```sql
USE quiz_db;

-- 查看用户表
SELECT id, username, role FROM user;

-- 查看题目表
SELECT id, question FROM question LIMIT 5;
```

**默认账号**:
- 管理员: `admin` / `admin123`
- 普通用户: `user1` / `123456`

---

## 三、后端部署

### 3.1 传输项目文件到Ubuntu
```bash
# 在Ubuntu中创建项目目录
sudo mkdir -p /opt/quiz
sudo chown -R $USER:$USER /opt/quiz

# 方法1: 从Windows使用SCP传输
# 在Windows PowerShell中执行:
scp -r D:\QUIZ\backend ubuntu@192.168.56.101:/opt/quiz/

# 方法2: 使用Git克隆（如果项目在GitHub）
cd /opt/quiz
git clone https://github.com/ECHOzdjd/QUIZ.git
cd QUIZ
```

### 3.2 修改后端配置
```bash
# 编辑配置文件
cd /opt/quiz/backend
vim src/main/resources/application.yml
```

**修改数据库配置**:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/quiz_db?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8
    username: root
    password: wywywy678  # 改为您的MySQL密码
    driver-class-name: com.mysql.cj.jdbc.Driver

server:
  port: 8080

# 注释或删除CORS配置，因为由Nginx处理
# web:
#   cors:
#     allowed-origins: "*"
```

**重要**: 删除或注释掉 `WebConfig.java` 中的CORS配置:
```bash
vim src/main/java/com/quiz/config/WebConfig.java
```

注释掉 `addCorsMappings` 方法中的内容,或者直接删除该配置类。

### 3.3 构建后端JAR包
```bash
cd /opt/quiz/backend

# 清理并打包（跳过测试）
mvn clean package -DskipTests

# 打包成功后，JAR包位于: target/quiz-backend-1.0.0.jar
ls -lh target/*.jar
```

### 3.4 创建systemd服务（推荐）
```bash
# 创建服务文件
sudo vim /etc/systemd/system/quiz-backend.service
```

**服务配置内容**:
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
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

**启动服务**:
```bash
# 重新加载systemd
sudo systemctl daemon-reload

# 启动服务
sudo systemctl start quiz-backend

# 设置开机自启
sudo systemctl enable quiz-backend

# 查看服务状态
sudo systemctl status quiz-backend

# 查看日志
sudo journalctl -u quiz-backend -f
```

### 3.5 验证后端运行
```bash
# 测试登录接口
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 应返回包含token的JSON响应
```

---

## 四、前端部署

### 4.1 在Windows上构建Vue前端
**在Windows PowerShell中执行**:
```powershell
# 进入项目目录
cd D:\QUIZ

# 安装依赖（如果还没有）
npm install

# 修改API地址为Nginx反向代理路径
# 编辑 src/utils/request.js，将 baseURL 改为 '/api'

# 构建生产版本
npm run build
npm run build

# 构建完成后，生成 dist 目录（Vue管理端）
# public 目录（用户端静态文件）已经存在
```

### 4.2 修改前端API配置
**编辑 `src/utils/request.js`**:
```javascript
const service = axios.create({
  baseURL: '/api',  // 改为 '/api'，让Nginx处理反向代理
  timeout: 15000,
  withCredentials: true
})
```

**重新构建**:
```powershell
npm run build
```

### 4.3 传输前端文件到Ubuntu
```bash
# 在Ubuntu上创建目录
sudo mkdir -p /var/www/quiz-admin
sudo mkdir -p /var/www/quiz-user

# 从Windows传输文件（在Windows PowerShell中）
# Vue管理端
scp -r D:\QUIZ\dist\* ubuntu@192.168.56.101:/tmp/quiz-admin/

# 用户端静态文件
scp D:\QUIZ\public\*.html ubuntu@192.168.56.101:/tmp/quiz-user/
scp D:\QUIZ\public\*.css ubuntu@192.168.56.101:/tmp/quiz-user/
scp D:\QUIZ\public\*.js ubuntu@192.168.56.101:/tmp/quiz-user/
```

### 4.4 在Ubuntu上部署前端文件
```bash
# 移动文件到Nginx目录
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

---

## 五、Nginx反向代理配置

### 5.1 创建Nginx配置文件
```bash
sudo vim /etc/nginx/sites-available/quiz
```

### 5.2 配置内容
```nginx
server {
    listen 80;
    server_name localhost;  # 或者您的域名/IP

    # 日志配置
    access_log /var/log/nginx/quiz_access.log;
    error_log /var/log/nginx/quiz_error.log;

    # 管理端前端 - Vue应用
    location /admin {
        alias /var/www/quiz-admin;
        try_files $uri $uri/ /admin/index.html;
        index index.html;
        
        # CORS头（如果需要）
        add_header 'Access-Control-Allow-Origin' '*' always;
        add_header 'Access-Control-Allow-Methods' 'GET, POST, PUT, DELETE, OPTIONS' always;
        add_header 'Access-Control-Allow-Headers' 'Content-Type, Authorization, token' always;
    }

    # 用户端前端 - 静态HTML
    location /user {
        alias /var/www/quiz-user;
        try_files $uri $uri/ /user/login.html;
        index login.html index.html;
        
        # CORS头
        add_header 'Access-Control-Allow-Origin' '*' always;
        add_header 'Access-Control-Allow-Methods' 'GET, POST, PUT, DELETE, OPTIONS' always;
        add_header 'Access-Control-Allow-Headers' 'Content-Type, Authorization, token' always;
    }

    # 后端API反向代理
    location /api/ {
        # 将 /api/* 代理到后端的 /*
        rewrite ^/api/(.*)$ /$1 break;
        
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # CORS头由Nginx统一处理
        add_header 'Access-Control-Allow-Origin' '*' always;
        add_header 'Access-Control-Allow-Methods' 'GET, POST, PUT, DELETE, OPTIONS' always;
        add_header 'Access-Control-Allow-Headers' 'Content-Type, Authorization, token' always;
        add_header 'Access-Control-Allow-Credentials' 'true' always;
        
        # 处理OPTIONS预检请求
        if ($request_method = 'OPTIONS') {
            return 204;
        }
        
        # 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # 根路径重定向
    location = / {
        return 301 /user/login.html;
    }

    # 处理404
    error_page 404 /404.html;
    location = /404.html {
        root /var/www/quiz-user;
    }
}
```

### 5.3 启用配置并重启Nginx
```bash
# 测试配置文件语法
sudo nginx -t

# 创建软链接启用站点
sudo ln -s /etc/nginx/sites-available/quiz /etc/nginx/sites-enabled/

# 删除默认配置（可选）
sudo rm /etc/nginx/sites-enabled/default

# 重新加载Nginx
sudo systemctl reload nginx

# 或者重启Nginx
sudo systemctl restart nginx

# 验证Nginx状态
sudo systemctl status nginx
```

---

## 六、配置防火墙（可选）

### 6.1 使用UFW配置防火墙
```bash
# 安装UFW（如果还没有）
sudo apt install -y ufw

# 允许SSH
sudo ufw allow 22/tcp

# 允许HTTP
sudo ufw allow 80/tcp

# 允许HTTPS（如果需要）
sudo ufw allow 443/tcp

# 启用防火墙
sudo ufw enable

# 查看状态
sudo ufw status
```

---

## 七、验证部署

### 7.1 检查服务状态
```bash
# 检查MySQL
sudo systemctl status mysql

# 检查后端服务
sudo systemctl status quiz-backend

# 检查Nginx
sudo systemctl status nginx

# 查看端口监听
sudo netstat -tlnp | grep -E '(80|8080|3306)'
```

### 7.2 测试访问
```bash
# 测试后端API（通过Nginx反向代理）
curl -X POST http://localhost/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 测试静态文件
curl http://localhost/user/login.html
curl http://localhost/admin/
```

### 7.3 浏览器访问
在Windows或其他设备上访问（假设Ubuntu IP为192.168.56.101）:

- **用户端登录页**: http://192.168.56.101/user/login.html
- **管理端登录页**: http://192.168.56.101/admin/
- **首页**: http://192.168.56.101/

### 7.4 查看日志
```bash
# Nginx访问日志
sudo tail -f /var/log/nginx/quiz_access.log

# Nginx错误日志
sudo tail -f /var/log/nginx/quiz_error.log

# 后端服务日志
sudo journalctl -u quiz-backend -f

# MySQL日志
sudo tail -f /var/log/mysql/error.log
```

---

## 八、故障排查

### 8.1 后端无法启动
```bash
# 检查Java版本
java -version

# 检查MySQL连接
mysql -u root -p quiz_db -e "SELECT 1;"

# 查看后端日志
sudo journalctl -u quiz-backend -n 100

# 手动运行JAR查看错误
cd /opt/quiz/backend
java -jar target/quiz-backend-1.0.0.jar
```

### 8.2 Nginx 502 Bad Gateway
```bash
# 检查后端是否运行
curl http://localhost:8080/login

# 检查Nginx错误日志
sudo tail -f /var/log/nginx/quiz_error.log

# 检查SELinux（如果启用）
sudo setenforce 0  # 临时禁用测试

# 重启服务
sudo systemctl restart quiz-backend
sudo systemctl restart nginx
```

### 8.3 前端无法访问后端API
```bash
# 检查Nginx反向代理配置
sudo nginx -t
cat /etc/nginx/sites-available/quiz

# 检查API路径
# 确保前端请求 /api/* 
# 浏览器开发者工具 -> Network 标签查看请求URL

# 测试反向代理
curl http://localhost/api/login
```

### 8.4 CORS跨域问题
- 确保后端**不配置**CORS（由Nginx处理）
- 检查Nginx配置中的CORS头设置
- 查看浏览器Console错误信息

### 8.5 数据库连接失败
```bash
# 检查MySQL是否运行
sudo systemctl status mysql

# 测试数据库连接
mysql -u root -p quiz_db -e "SHOW TABLES;"

# 检查防火墙
sudo ufw status

# 查看MySQL错误日志
sudo tail -f /var/log/mysql/error.log
```

---

## 九、性能优化建议

### 9.1 Nginx优化
```nginx
# 编辑 /etc/nginx/nginx.conf
worker_processes auto;
worker_connections 1024;

# 启用Gzip压缩
gzip on;
gzip_vary on;
gzip_min_length 1024;
gzip_types text/plain text/css text/xml text/javascript application/javascript application/json;

# 静态文件缓存
location ~* \.(jpg|jpeg|png|gif|ico|css|js)$ {
    expires 7d;
    add_header Cache-Control "public, immutable";
}
```

### 9.2 MySQL优化
```bash
# 编辑 /etc/mysql/mysql.conf.d/mysqld.cnf
sudo vim /etc/mysql/mysql.conf.d/mysqld.cnf

# 添加/修改
[mysqld]
max_connections = 200
innodb_buffer_pool_size = 256M
query_cache_type = 1
query_cache_size = 32M

# 重启MySQL
sudo systemctl restart mysql
```

### 9.3 Java后端优化
```bash
# 修改 systemd 服务文件增加JVM参数
sudo vim /etc/systemd/system/quiz-backend.service

# 修改 ExecStart
ExecStart=/usr/bin/java -Xms512m -Xmx1024m -jar /opt/quiz/backend/target/quiz-backend-1.0.0.jar

# 重新加载并重启
sudo systemctl daemon-reload
sudo systemctl restart quiz-backend
```

---

## 十、备份策略

### 10.1 数据库备份
```bash
# 创建备份脚本
sudo vim /opt/backup/backup-mysql.sh

#!/bin/bash
BACKUP_DIR="/opt/backup/mysql"
DATE=$(date +%Y%m%d_%H%M%S)
mkdir -p $BACKUP_DIR
mysqldump -u root -pwywywy678 quiz_db > $BACKUP_DIR/quiz_db_$DATE.sql
# 保留最近7天的备份
find $BACKUP_DIR -name "*.sql" -mtime +7 -delete

# 设置执行权限
sudo chmod +x /opt/backup/backup-mysql.sh

# 添加定时任务（每天凌晨2点）
sudo crontab -e
0 2 * * * /opt/backup/backup-mysql.sh
```

### 10.2 应用备份
```bash
# 备份后端JAR和配置
tar -czf /opt/backup/quiz-backend-$(date +%Y%m%d).tar.gz /opt/quiz/backend

# 备份前端文件
tar -czf /opt/backup/quiz-frontend-$(date +%Y%m%d).tar.gz /var/www/quiz-admin /var/www/quiz-user
```

---

## 十一、常用命令速查

### 服务管理
```bash
# 启动/停止/重启/状态
sudo systemctl start quiz-backend
sudo systemctl stop quiz-backend
sudo systemctl restart quiz-backend
sudo systemctl status quiz-backend

sudo systemctl restart nginx
sudo systemctl reload nginx
sudo systemctl status nginx

sudo systemctl restart mysql
sudo systemctl status mysql
```

### 日志查看
```bash
# 后端日志
sudo journalctl -u quiz-backend -f

# Nginx日志
sudo tail -f /var/log/nginx/quiz_access.log
sudo tail -f /var/log/nginx/quiz_error.log

# MySQL日志
sudo tail -f /var/log/mysql/error.log
```

### 端口和进程
```bash
# 查看端口占用
sudo netstat -tlnp | grep 8080
sudo netstat -tlnp | grep 80
sudo netstat -tlnp | grep 3306

# 查看进程
ps aux | grep java
ps aux | grep nginx
ps aux | grep mysql
```

---

## 十二、访问地址总结

**Ubuntu虚拟机IP**: 192.168.56.101 (示例,请替换为实际IP)

| 功能 | URL | 说明 |
|------|-----|------|
| 用户登录 | http://192.168.56.101/user/login.html | 普通用户登录页面 |
| 用户注册 | http://192.168.56.101/user/login.html | 切换到注册页面 |
| 答题页面 | http://192.168.56.101/user/quiz.html | 用户答题界面 |
| 管理员登录 | http://192.168.56.101/admin/ | 管理员登录页面 |
| 用户管理 | http://192.168.56.101/admin/#/user | 管理员-用户管理 |
| 题目管理 | http://192.168.56.101/admin/#/question | 管理员-题目管理 |
| 后端API | http://192.168.56.101/api/* | API接口（由Nginx代理）|

**默认账号**:
- 管理员: `admin` / `admin123`
- 普通用户: `user1` / `123456`

---

## 附录: 完整部署脚本

可以创建一个自动化部署脚本 `deploy.sh`:

```bash
#!/bin/bash

echo "=== Quiz系统自动部署脚本 ==="

# 1. 安装依赖
echo "[1/8] 安装系统依赖..."
sudo apt update
sudo apt install -y openjdk-17-jdk maven mysql-server nginx nodejs npm

# 2. 配置MySQL
echo "[2/8] 配置MySQL..."
sudo systemctl start mysql
sudo systemctl enable mysql

# 3. 导入数据库
echo "[3/8] 导入数据库..."
mysql -u root -p < ~/quiz_db_full.sql

# 4. 构建后端
echo "[4/8] 构建后端..."
cd /opt/quiz/backend
mvn clean package -DskipTests

# 5. 创建systemd服务
echo "[5/8] 配置后端服务..."
sudo cp /opt/quiz/quiz-backend.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl start quiz-backend
sudo systemctl enable quiz-backend

# 6. 部署前端
echo "[6/8] 部署前端文件..."
sudo mkdir -p /var/www/quiz-admin /var/www/quiz-user
sudo cp -r /tmp/quiz-admin/* /var/www/quiz-admin/
sudo cp -r /tmp/quiz-user/* /var/www/quiz-user/
sudo chown -R www-data:www-data /var/www/quiz-*

# 7. 配置Nginx
echo "[7/8] 配置Nginx..."
sudo cp /opt/quiz/nginx-quiz.conf /etc/nginx/sites-available/quiz
sudo ln -s /etc/nginx/sites-available/quiz /etc/nginx/sites-enabled/
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx

# 8. 验证部署
echo "[8/8] 验证部署..."
sleep 3
curl -s http://localhost/api/login > /dev/null && echo "✓ 后端API正常" || echo "✗ 后端API异常"
curl -s http://localhost/user/login.html > /dev/null && echo "✓ 用户端正常" || echo "✗ 用户端异常"
curl -s http://localhost/admin/ > /dev/null && echo "✓ 管理端正常" || echo "✗ 管理端异常"

echo "=== 部署完成! ==="
echo "访问地址: http://$(hostname -I | awk '{print $1}')/user/login.html"
```

---

**文档版本**: v2.0  
**最后更新**: 2025-12-11  
**适用系统**: Ubuntu 18.04 LTS  
**部署模式**: Nginx反向代理 + 跨域处理

````

# 测试配置
sudo nginx -t

# 重启Nginx
sudo systemctl restart nginx
```

---

## 六、访问系统

### 6.1 访问地址
- **用户端**: http://your-server-ip:8082
- **管理端**: http://your-server-ip:8081/admin-login.html
- **后端API**: http://your-server-ip:8080（通过Nginx代理访问）

### 6.2 测试流程
1. 访问用户端 -> 注册/登录 -> 开始测试
2. 访问管理端 -> 管理员登录(admin/admin123) -> 管理用户和题目

---

## 七、系统维护

### 7.1 查看后端日志
```bash
# 如果使用nohup运行
tail -f quiz.log

# 查看Nginx日志
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

### 7.2 重启服务
```bash
# 重启后端
pkill -f quiz-backend
nohup java -jar target/quiz-backend-1.0.0.jar > quiz.log 2>&1 &

# 重启Nginx
sudo systemctl restart nginx

# 重启MySQL
sudo systemctl restart mysql
```

### 7.3 停止服务
```bash
# 停止后端
pkill -f quiz-backend

# 停止Nginx
sudo systemctl stop nginx
```

---

## 八、常见问题

### 8.1 跨域问题
- 跨域由Nginx处理，已在配置中添加CORS头
- 确保Nginx配置中的CORS设置正确

### 8.2 数据库连接失败
```bash
# 检查MySQL服务
sudo systemctl status mysql

# 检查防火墙
sudo ufw status

# 测试数据库连接
mysql -u root -p -e "SELECT 1"
```

### 8.3 端口被占用
```bash
# 查看端口占用
sudo netstat -tlnp | grep 8080
sudo netstat -tlnp | grep 8081
sudo netstat -tlnp | grep 8082

# 杀死进程
sudo kill -9 <PID>
```

### 8.4 权限问题
```bash
# 重新设置权限
sudo chown -R www-data:www-data /var/www/quiz-admin
sudo chown -R www-data:www-data /var/www/quiz-user
sudo chmod -R 755 /var/www/
```

---

## 九、验收检查清单

### 用户端功能
- [ ] 用户注册（默认普通用户）
- [ ] 用户登录（JWT验证）
- [ ] 开始测试并查看结果

### 管理端功能
- [ ] 管理员登录（只有管理员能登录）
- [ ] 添加用户（可选择角色：普通用户/管理员）
- [ ] 删除用户
- [ ] 重置用户密码为123456
- [ ] 添加题目
- [ ] 删除题目
- [ ] 修改题目
- [ ] 按关键词查询用户
- [ ] 按关键词查询题目
- [ ] 分页显示用户列表
- [ ] 分页显示题目列表

### 后端功能
- [ ] JWT权限控制
- [ ] 区分普通用户/管理员登录
- [ ] 提供用户端API支持
- [ ] 提供管理端API支持

### 部署配置
- [ ] 数据库部署到Ubuntu MySQL
- [ ] 前端部署到Nginx /var/www目录
- [ ] Nginx反向代理后端
- [ ] Nginx处理跨域访问

---

## 十、备份与恢复

### 10.1 数据库备份
```bash
# 备份数据库
mysqldump -u root -p quiz_db > quiz_db_backup.sql

# 恢复数据库
mysql -u root -p quiz_db < quiz_db_backup.sql
```

### 10.2 前端备份
```bash
# 备份前端文件
tar -czf quiz-frontend-backup.tar.gz /var/www/quiz-admin /var/www/quiz-user
```

---

## 联系与支持

如有问题，请检查：
1. 所有服务是否正常运行
2. 端口是否被防火墙阻止
3. 日志文件中的错误信息
4. Nginx配置是否正确
