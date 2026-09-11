-- data.sql 初始化测试数据
-- 注意：这里密码明文 123456；实际业务要BCrypt加密，实训演示直接写明文仅用于本地调试
INSERT INTO sys_user(username, password, nickname, role)
VALUES
    ('admin','123456','系统管理员','ADMIN'),
    ('student01','123456','校园测试用户','USER');
