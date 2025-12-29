# 学生成绩管理系统后端

**GitHub仓库**: https://github.com/Airiyaa/student-grade-management-backend

## 已完成功能

### 1. 基础架构
- ✅ Spring Boot 3.3.4 + MyBatis Plus 3.5.7
- ✅ JWT 认证与授权
- ✅ 统一响应格式 ApiResponse
- ✅ 统一异常处理 GlobalExceptionHandler
- ✅ 响应码枚举 ResponseCode
- ✅ CORS 跨域配置
- ✅ Swagger/OpenAPI 文档

### 2. 安全与认证
- ✅ JWT Token 生成与验证
- ✅ Spring Security 配置
- ✅ 密码 BCrypt 加密
- ✅ 接口权限控制（@PreAuthorize）

### 3. 用户与权限管理
- ✅ 用户 CRUD（分页、VO 脱敏）
- ✅ 角色 CRUD
- ✅ 权限 CRUD
- ✅ 用户-角色绑定
- ✅ 角色-权限绑定

### 4. 课程与教学班
- ✅ 课程 CRUD（业务校验：课程编号唯一性）
- ✅ 教学班 CRUD（业务校验：课程/教师存在性）

### 5. 选课管理
- ✅ 选课/退课（业务校验：容量、重复选课、同课程冲突）
- ✅ 查看选课名单

### 6. 成绩管理
- ✅ 成绩录入/修改（业务校验：学生是否在该班级）
- ✅ 综合成绩自动计算（权重：20%、20%、20%、40%）
- ✅ 成绩等级自动生成（A/B/C/D/F）
- ✅ 按班级查询成绩

### 7. 统计分析
- ✅ 班级成绩汇总（平均分、最高分、最低分、通过率）
- ✅ 成绩分布统计（A/B/C/D/F 等级分布）
- ✅ 学生成绩趋势（最近10条记录）

### 8. 日志审计
- ✅ 登录日志记录（成功/失败）
- ✅ 操作日志记录（AOP 自动记录增删改操作）
- ✅ 日志查询接口（分页）

### 9. 测试
- ✅ MockMvc 集成测试（登录、成绩录入）
- ✅ 测试配置与示例

### 10. 个人中心
- ✅ 获取当前用户信息
- ✅ 修改密码

### 11. 学生专用接口
- ✅ 查看我的成绩
- ✅ 查看指定课程成绩
- ✅ 查看我的选课

### 12. 系统功能
- ✅ 健康检查接口

### 13. 部署
- ✅ Dockerfile
- ✅ docker-compose.yml
- ✅ 生产环境配置（application-prod.yml）
- ✅ 完整文档（API 文档、部署指南、更新日志）

## 权限说明

- **ADMIN**：管理员，可访问所有接口
- **TEACHER**：教师，可创建教学班、录入成绩、查看选课名单
- **STUDENT**：学生，可选课/退课、查看自己的成绩

## 接口列表

### 认证
- `POST /api/v1/auth/login` - 登录（公开）
- `POST /api/v1/auth/register` - 注册（公开）

### 用户管理（需 ADMIN）
- `GET /api/v1/users` - 用户列表（分页）
- `GET /api/v1/users/{id}` - 用户详情
- `POST /api/v1/users` - 创建用户
- `PUT /api/v1/users/{id}` - 更新用户
- `DELETE /api/v1/users/{id}` - 删除用户
- `POST /api/v1/users/{id}/roles` - 绑定角色

### 角色管理（需 ADMIN）
- `GET /api/v1/roles` - 角色列表
- `POST /api/v1/roles` - 创建角色
- `PUT /api/v1/roles/{id}` - 更新角色
- `DELETE /api/v1/roles/{id}` - 删除角色
- `POST /api/v1/roles/{id}/permissions` - 绑定权限

### 权限管理（需 ADMIN）
- `GET /api/v1/permissions` - 权限列表
- `POST /api/v1/permissions` - 创建权限
- `PUT /api/v1/permissions/{id}` - 更新权限
- `DELETE /api/v1/permissions/{id}` - 删除权限

### 课程管理
- `GET /api/v1/courses` - 课程列表（公开）
- `GET /api/v1/courses/{id}` - 课程详情（公开）
- `POST /api/v1/courses` - 创建课程（需 ADMIN）
- `PUT /api/v1/courses/{id}` - 更新课程（需 ADMIN）
- `DELETE /api/v1/courses/{id}` - 删除课程（需 ADMIN）

### 教学班管理
- `GET /api/v1/classes` - 教学班列表（公开）
- `GET /api/v1/classes/{id}` - 教学班详情（公开）
- `POST /api/v1/classes` - 创建教学班（需 ADMIN/TEACHER）
- `PUT /api/v1/classes/{id}` - 更新教学班（需 ADMIN/TEACHER）
- `DELETE /api/v1/classes/{id}` - 删除教学班（需 ADMIN）

### 选课管理
- `GET /api/v1/classes/{id}/students` - 查看选课名单（需 ADMIN/TEACHER）
- `POST /api/v1/classes/{id}/enroll` - 选课（需 STUDENT/ADMIN）
- `DELETE /api/v1/classes/{id}/enroll` - 退课（需 STUDENT/ADMIN）

### 成绩管理
- `GET /api/v1/grades` - 成绩列表（需 ADMIN/TEACHER）
- `GET /api/v1/grades/{id}` - 成绩详情（公开）
- `POST /api/v1/grades` - 录入成绩（需 ADMIN/TEACHER）
- `PUT /api/v1/grades/{id}` - 更新成绩（需 ADMIN/TEACHER）
- `GET /api/v1/grades/class/{classId}` - 按班级查询成绩（需 ADMIN/TEACHER）

### 统计分析（需 ADMIN/TEACHER）
- `GET /api/v1/analytics/class/{classId}/summary` - 班级成绩汇总
- `GET /api/v1/analytics/class/{classId}/distribution` - 成绩分布统计
- `GET /api/v1/analytics/student/{studentId}/trend` - 学生成绩趋势

### 日志查询（需 ADMIN）
- `GET /api/v1/logs/login` - 登录日志（分页）
- `GET /api/v1/logs/operation` - 操作日志（分页）

### 个人中心
- `GET /api/v1/profile/me` - 获取当前用户信息（需登录）
- `PUT /api/v1/profile/password` - 修改密码（需登录）

### 学生专用
- `GET /api/v1/student/grades/my` - 查看我的成绩（需 STUDENT）
- `GET /api/v1/student/grades/class/{classId}` - 查看指定课程成绩（需 STUDENT）
- `GET /api/v1/student/selections/my` - 查看我的选课（需 STUDENT）

### 系统
- `GET /api/v1/health` - 健康检查（公开）

## 启动步骤

1. 创建数据库：
```sql
CREATE DATABASE sgm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行建表脚本：
```bash
mysql -u root -p sgm < sql/schema.sql
```

3. 修改配置：
编辑 `src/main/resources/application-dev.yml`，修改数据库连接信息、JWT 密钥等。

4. 启动项目：
```bash
mvn spring-boot:run
```

5. 访问 Swagger：
http://localhost:8080/swagger-ui.html

## 注意事项

1. JWT 密钥请修改 `application-dev.yml` 中的 `jwt.secret`，使用强密钥。
2. 数据库连接信息请根据实际情况修改。
3. 首次使用需要创建管理员用户和角色，建议通过 SQL 脚本初始化。
4. 角色编码约定：`ADMIN`、`TEACHER`、`STUDENT`（需要在 roles 表中创建对应角色）。
