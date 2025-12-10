-- 创建数据库
CREATE DATABASE IF NOT EXISTS quiz_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE quiz_db;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
  `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色：user-普通用户，admin-管理员',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 题目表
CREATE TABLE IF NOT EXISTS `question` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '题目ID',
  `question` TEXT NOT NULL COMMENT '题目内容',
  `answers_json` TEXT NOT NULL COMMENT '答案选项(JSON格式)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- 插入默认管理员账号（用户名：admin，密码：admin123）
-- 密码使用MD5加密：admin123 -> 0192023a7bbd73250516f069df18b500
INSERT INTO `user` (`username`, `password`, `role`) VALUES 
('admin', '0192023a7bbd73250516f069df18b500', 'admin');

-- 插入测试普通用户（用户名：user1，密码：123456）
-- 密码使用MD5加密：123456 -> e10adc3949ba59abbe56e057f20f883e
INSERT INTO `user` (`username`, `password`, `role`) VALUES 
('user1', 'e10adc3949ba59abbe56e057f20f883e', 'user');

-- 插入示例题目
INSERT INTO `question` (`question`, `answers_json`) VALUES 
('法国的首都是哪个城市？', '[{"text":"伦敦","correct":false},{"text":"柏林","correct":false},{"text":"巴黎","correct":true},{"text":"马德里","correct":false}]'),
('哪个星球被称为红色星球？', '[{"text":"金星","correct":false},{"text":"火星","correct":true},{"text":"木星","correct":false},{"text":"土星","correct":false}]'),
('地球上最大的海洋是？', '[{"text":"大西洋","correct":false},{"text":"印度洋","correct":false},{"text":"北冰洋","correct":false},{"text":"太平洋","correct":true}]'),
('以下哪个不是编程语言？', '[{"text":"Java","correct":false},{"text":"Python","correct":false},{"text":"香蕉","correct":true},{"text":"JavaScript","correct":false}]'),
('金的化学符号是？', '[{"text":"Go","correct":false},{"text":"Gd","correct":false},{"text":"Au","correct":true},{"text":"Ag","correct":false}]');

-- 查看数据
SELECT * FROM user;
SELECT * FROM question;
