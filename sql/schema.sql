-- 学生成绩管理系统核心表结构（MySQL 8, InnoDB, utf8mb4）
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS users (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    username        VARCHAR(50) NOT NULL UNIQUE COMMENT '登录名',
    password        VARCHAR(255) NOT NULL COMMENT 'BCrypt 密文',
    email           VARCHAR(100) COMMENT '邮箱',
    real_name       VARCHAR(50) COMMENT '姓名',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1正常 2锁定',
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS roles (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(50) NOT NULL COMMENT '角色名',
    code            VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1正常',
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_roles_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS permissions (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(100) NOT NULL COMMENT '权限名称',
    code            VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码',
    type            VARCHAR(20) COMMENT '模块/功能/操作/数据',
    level           TINYINT COMMENT '权限级别',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1正常',
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_permissions_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

CREATE TABLE IF NOT EXISTS user_roles (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    role_id         BIGINT NOT NULL,
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-角色关联';

CREATE TABLE IF NOT EXISTS role_permissions (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id         BIGINT NOT NULL,
    perm_id         BIGINT NOT NULL,
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_perm (role_id, perm_id),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles (id),
    CONSTRAINT fk_role_permissions_perm FOREIGN KEY (perm_id) REFERENCES permissions (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-权限关联';

CREATE TABLE IF NOT EXISTS courses (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_code     VARCHAR(50) NOT NULL UNIQUE COMMENT '课程编号',
    course_name     VARCHAR(100) NOT NULL COMMENT '课程名称',
    credits         DECIMAL(3,1) COMMENT '学分',
    course_type     VARCHAR(50) COMMENT '课程类型',
    description     TEXT COMMENT '描述',
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_course_code (course_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

CREATE TABLE IF NOT EXISTS teaching_classes (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_code      VARCHAR(50) NOT NULL UNIQUE COMMENT '教学班编号',
    course_id       BIGINT NOT NULL,
    teacher_id      BIGINT NOT NULL,
    semester        VARCHAR(50) COMMENT '学期',
    capacity        INT NOT NULL DEFAULT 50 COMMENT '容量',
    current_count   INT NOT NULL DEFAULT 0 COMMENT '已选人数',
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_teaching_classes_course FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT fk_teaching_classes_teacher FOREIGN KEY (teacher_id) REFERENCES users (id),
    UNIQUE KEY uk_class_code (class_code),
    KEY idx_teaching_classes_course (course_id),
    KEY idx_teaching_classes_teacher (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学班表';

CREATE TABLE IF NOT EXISTS class_students (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_id        BIGINT NOT NULL,
    student_id      BIGINT NOT NULL,
    enroll_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_class_student (class_id, student_id),
    CONSTRAINT fk_class_students_class FOREIGN KEY (class_id) REFERENCES teaching_classes (id),
    CONSTRAINT fk_class_students_student FOREIGN KEY (student_id) REFERENCES users (id),
    KEY idx_class_students_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课记录';

CREATE TABLE IF NOT EXISTS grades (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id          BIGINT NOT NULL,
    class_id            BIGINT NOT NULL,
    usual_score         DECIMAL(5,2) COMMENT '平时',
    midterm_score       DECIMAL(5,2) COMMENT '期中',
    experiment_score    DECIMAL(5,2) COMMENT '实验',
    final_score         DECIMAL(5,2) COMMENT '期末',
    comprehensive_score DECIMAL(5,2) COMMENT '综合',
    grade_level         VARCHAR(10) COMMENT '等级',
    create_time         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_grades_student FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT fk_grades_class FOREIGN KEY (class_id) REFERENCES teaching_classes (id),
    UNIQUE KEY uk_grade_student_class (student_id, class_id),
    KEY idx_grades_class (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

CREATE TABLE IF NOT EXISTS operation_logs (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT,
    action          VARCHAR(100) NOT NULL COMMENT '动作',
    resource        VARCHAR(200) COMMENT '资源',
    ip              VARCHAR(64) COMMENT 'IP',
    detail          TEXT COMMENT '详情',
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_operation_logs_user (user_id),
    CONSTRAINT fk_operation_logs_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

CREATE TABLE IF NOT EXISTS login_logs (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT,
    ip              VARCHAR(64) COMMENT 'IP',
    user_agent      VARCHAR(255) COMMENT 'UA',
    status          TINYINT COMMENT '0失败 1成功',
    message         VARCHAR(255) COMMENT '描述',
    create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_login_logs_user (user_id),
    CONSTRAINT fk_login_logs_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志';

SET FOREIGN_KEY_CHECKS = 1;
