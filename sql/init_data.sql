-- 初始化数据脚本
SET NAMES utf8mb4;

-- 插入角色
INSERT INTO roles (name, code, status) VALUES
('系统管理员', 'ADMIN', 1),
('教师', 'TEACHER', 1),
('学生', 'STUDENT', 1);

-- 插入权限（示例）
INSERT INTO permissions (name, code, type, level, status) VALUES
('用户管理', 'USER_MANAGE', 'MODULE', 1, 1),
('角色管理', 'ROLE_MANAGE', 'MODULE', 1, 1),
('课程管理', 'COURSE_MANAGE', 'MODULE', 1, 1),
('教学班管理', 'CLASS_MANAGE', 'MODULE', 1, 1),
('成绩管理', 'GRADE_MANAGE', 'MODULE', 1, 1),
('选课管理', 'SELECTION_MANAGE', 'MODULE', 1, 1);

-- 为 ADMIN 角色分配所有权限
INSERT INTO role_permissions (role_id, perm_id)
SELECT 1, id FROM permissions;

-- 创建默认管理员用户（密码：admin123，BCrypt 加密后）
-- 注意：实际使用时需要通过注册接口或手动加密后插入
-- 示例：$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy 对应 admin123
INSERT INTO users (username, password, real_name, status) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '系统管理员', 1);

-- 为管理员分配 ADMIN 角色
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);
