-- schema.sql 建表结构脚本
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 用户表 sys_user
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
                            `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                            `username` varchar(50) NOT NULL COMMENT '登录用户名',
                            `password` varchar(100) NOT NULL COMMENT '密码(项目中建议BCrypt加密存储)',
                            `nickname` varchar(50) DEFAULT NULL COMMENT '用户昵称',
                            `role` varchar(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER普通用户 / ADMIN管理员',
                            `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                            PRIMARY KEY (`id`),
                            UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 聊天记录表 chat_record
DROP TABLE IF EXISTS `chat_record`;
CREATE TABLE `chat_record` (
                               `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                               `user_id` bigint NOT NULL COMMENT '关联用户ID(sys_user.id)',
                               `session_id` varchar(100) NOT NULL COMMENT '会话唯一标识，同一次多轮对话共用',
                               `user_message` text COMMENT '用户提问内容',
                               `ai_message` text COMMENT 'AI返回回答内容',
                               `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消息时间',
                               PRIMARY KEY (`id`),
                               KEY `idx_user_id` (`user_id`),
                               KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI聊天历史记录表';

-- 知识库文档表 knowledge_doc
DROP TABLE IF EXISTS `knowledge_doc`;
CREATE TABLE `knowledge_doc` (
                                 `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                 `doc_name` varchar(100) NOT NULL COMMENT '文档显示名称',
                                 `file_path` varchar(255) DEFAULT NULL COMMENT '服务器本地存储文件路径',
                                 `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1正常，0逻辑删除',
                                 `create_user_id` bigint DEFAULT NULL COMMENT '上传人ID(sys_user.id)',
                                 `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库上传文档表';

SET FOREIGN_KEY_CHECKS = 1;
