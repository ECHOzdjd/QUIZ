<<<<<<< HEAD
# Quiz前后端系统快速启动指南

## 一、本地开发环境快速启动

### 1. 启动MySQL数据库
```bash
# 导入数据库
mysql -u root -p < backend/database.sql
```

### 2. 启动后端服务
```bash
cd backend
mvn clean package
java -jar target/quiz-backend-1.0.0.jar
```

### 3. 启动Vue管理端（开发模式）
```bash
npm install
npm run serve
# 访问: http://localhost:8080
```

### 4. 访问用户端
直接在浏览器打开:
- `public/login.html` - 用户登录
- `public/quiz.html` - 答题页面

---

## 二、生产环境部署（Ubuntu 18.04）

### 第一步：准备环境
```bash
# 安装所需软件
sudo apt update
sudo apt install -y openjdk-8-jdk mysql-server nginx nodejs npm maven

# 启动服务
sudo systemctl start mysql nginx
```

### 第二步：配置数据库
```bash
# 创建数据库
mysql -u root -p < backend/database.sql
```

### 第三步：部署后端
```bash
cd backend
mvn clean package
nohup java -jar target/quiz-backend-1.0.0.jar > quiz.log 2>&1 &
```

### 第四步：构建前端
```bash
# 构建Vue管理端
npm install
npm run build

# 部署文件
sudo mkdir -p /var/www/quiz-admin /var/www/quiz-user
sudo cp -r dist/* /var/www/quiz-admin/
sudo cp public/*.html public/*.css public/*.js /var/www/quiz-user/
```

### 第五步：配置Nginx
```bash
# 复制配置文件
sudo cp nginx.conf /etc/nginx/sites-available/quiz
sudo ln -s /etc/nginx/sites-available/quiz /etc/nginx/sites-enabled/

# 重启Nginx
sudo nginx -t
sudo systemctl restart nginx
```

### 第六步：访问系统
- 用户端: http://服务器IP:8082
- 管理端: http://服务器IP:8081

---

## 三、默认账号

### 管理员账号
- 用户名: `admin`
- 密码: `admin123`

### 测试用户
- 用户名: `user1`
- 密码: `123456`

---

## 四、功能验收

### ✅ 用户端
1. 访问 http://服务器IP:8082
2. 注册新用户
3. 登录并开始测试
4. 查看测试结果

### ✅ 管理端
1. 访问 http://服务器IP:8081/admin-login.html
2. 使用管理员账号登录
3. 测试以下功能:
   - 用户管理（增删改查、重置密码、角色设置）
   - 题目管理（增删改查）
   - 关键词搜索
   - 分页显示

---

## 五、故障排查

### 后端无法启动
```bash
# 查看日志
tail -f quiz.log

# 检查端口
sudo netstat -tlnp | grep 8080
```

### 前端无法访问
```bash
# 检查Nginx状态
sudo systemctl status nginx

# 查看Nginx日志
sudo tail -f /var/log/nginx/error.log
```

### 数据库连接失败
```bash
# 检查MySQL状态
sudo systemctl status mysql

# 测试连接
mysql -u root -p -e "USE quiz_db; SELECT COUNT(*) FROM user;"
```

---

## 六、常用命令

```bash
# 重启后端
pkill -f quiz-backend
nohup java -jar backend/target/quiz-backend-1.0.0.jar > quiz.log 2>&1 &

# 重启Nginx
sudo systemctl restart nginx

# 查看所有服务状态
sudo systemctl status mysql nginx

# 查看端口占用
sudo netstat -tlnp | grep -E '8080|8081|8082'
```

---

## 技术支持

详细部署文档请参阅: `DEPLOYMENT.md`
=======
# quizbgd
>>>>>>> 9ad2febb2538005de05d32f3c9205e2ecb9af6ef
