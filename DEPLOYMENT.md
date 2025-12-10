# Quiz系统部署文档

## 系统架构
- **管理端前端**: Vue + Element UI（端口8081）
- **用户端前端**: HTML/CSS/JS（端口8082）
- **后端服务**: Java Spring Boot（端口8080）
- **数据库**: MySQL 5.7+
- **Web服务器**: Nginx（反向代理 + 静态资源服务）

---

## 一、环境准备

### 1.1 Ubuntu 18.04虚拟机准备
```bash
# 更新系统
sudo apt update
sudo apt upgrade -y

# 安装必要工具
sudo apt install -y wget curl vim git
```

### 1.2 安装Java环境
```bash
# 安装OpenJDK 8
sudo apt install -y openjdk-8-jdk

# 验证安装
java -version
```

### 1.3 安装MySQL数据库
```bash
# 安装MySQL
sudo apt install -y mysql-server

# 启动MySQL服务
sudo systemctl start mysql
sudo systemctl enable mysql

# 安全配置（设置root密码）
sudo mysql_secure_installation

# 登录MySQL
sudo mysql -u root -p
```

### 1.4 安装Nginx
```bash
# 安装Nginx
sudo apt install -y nginx

# 启动Nginx
sudo systemctl start nginx
sudo systemctl enable nginx

# 验证Nginx运行
curl http://localhost
```

### 1.5 安装Node.js（用于构建Vue项目）
```bash
# 安装Node.js 14.x
curl -fsSL https://deb.nodesource.com/setup_14.x | sudo -E bash -
sudo apt install -y nodejs

# 验证安装
node -v
npm -v
```

### 1.6 安装Maven（用于构建Java项目）
```bash
# 安装Maven
sudo apt install -y maven

# 验证安装
mvn -version
```

---

## 二、数据库部署

### 2.1 创建数据库和表
```bash
# 登录MySQL
mysql -u root -p

# 执行数据库初始化脚本
source /path/to/quizbgd/backend/database.sql

# 或者直接导入
mysql -u root -p < /path/to/quizbgd/backend/database.sql
```

### 2.2 验证数据
```sql
USE quiz_db;

-- 查看用户表
SELECT * FROM user;

-- 查看题目表
SELECT * FROM question;
```

### 2.3 默认账号信息
- **管理员账号**: admin / admin123
- **测试用户**: user1 / 123456

---

## 三、后端部署

### 3.1 配置数据库连接
编辑 `backend/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/quiz_db?useSSL=false&serverTimezone=UTC
    username: root
    password: your_mysql_password  # 修改为你的MySQL密码
```

### 3.2 构建后端项目
```bash
cd /path/to/quizbgd/backend

# 使用Maven打包
mvn clean package -DskipTests

# 打包成功后，jar包位于 target/quiz-backend-1.0.0.jar
```

### 3.3 运行后端服务
```bash
# 方式1: 直接运行
java -jar target/quiz-backend-1.0.0.jar

# 方式2: 后台运行
nohup java -jar target/quiz-backend-1.0.0.jar > quiz.log 2>&1 &

# 查看日志
tail -f quiz.log

# 查看进程
ps aux | grep quiz-backend
```

### 3.4 验证后端服务
```bash
# 测试后端API
curl http://localhost:8080/login
```

---

## 四、前端部署

### 4.1 构建Vue管理端
```bash
cd /path/to/quizbgd

# 安装依赖
npm install

# 构建生产版本
npm run build

# 构建完成后，生成dist目录
```

### 4.2 部署到Nginx

#### 创建前端目录
```bash
# 创建目录结构
sudo mkdir -p /var/www/quiz-admin
sudo mkdir -p /var/www/quiz-user

# 复制Vue管理端（dist目录）
sudo cp -r /path/to/quizbgd/dist/* /var/www/quiz-admin/

# 复制用户端HTML文件
sudo cp /path/to/quizbgd/public/*.html /var/www/quiz-user/
sudo cp /path/to/quizbgd/public/*.css /var/www/quiz-user/
sudo cp /path/to/quizbgd/public/*.js /var/www/quiz-user/

# 设置权限
sudo chown -R www-data:www-data /var/www/quiz-admin
sudo chown -R www-data:www-data /var/www/quiz-user
sudo chmod -R 755 /var/www/quiz-admin
sudo chmod -R 755 /var/www/quiz-user
```

---

## 五、Nginx配置

### 5.1 创建Nginx配置文件
```bash
sudo vim /etc/nginx/sites-available/quiz
```

### 5.2 配置内容（见nginx.conf文件）

### 5.3 启用配置
```bash
# 创建软链接
sudo ln -s /etc/nginx/sites-available/quiz /etc/nginx/sites-enabled/

# 删除默认配置（可选）
sudo rm /etc/nginx/sites-enabled/default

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
