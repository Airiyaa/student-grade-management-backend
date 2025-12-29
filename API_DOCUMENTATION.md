# API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api/v1`
- **认证方式**: JWT Bearer Token
- **Content-Type**: `application/json`

## 响应格式

所有接口统一返回格式：

```json
{
  "code": 0,
  "message": "操作成功",
  "data": {}
}
```

### 响应码说明

- `0`: 成功
- `4001`: 参数错误
- `4002`: 用户名已存在
- `4003`: 资源不存在
- `4004`: 已选该班级
- `4005`: 容量已满
- `4011`: 未授权（未登录）
- `4013`: 禁止访问（权限不足）
- `5000`: 服务器错误

## 接口列表

### 1. 认证接口

#### 1.1 用户登录
- **URL**: `/auth/login`
- **Method**: `POST`
- **权限**: 公开
- **请求体**:
```json
{
  "username": "admin",
  "password": "admin123"
}
```
- **响应**:
```json
{
  "code": 0,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 7200
  }
}
```

#### 1.2 用户注册
- **URL**: `/auth/register`
- **Method**: `POST`
- **权限**: 公开
- **请求体**: 同登录

### 2. 用户管理（需 ADMIN）

#### 2.1 用户列表
- **URL**: `/users`
- **Method**: `GET`
- **权限**: ADMIN
- **参数**: `current=1&size=20`
- **响应**: 分页用户列表（VO，不含密码）

#### 2.2 创建用户
- **URL**: `/users`
- **Method**: `POST`
- **权限**: ADMIN
- **请求体**:
```json
{
  "username": "student1",
  "password": "password123",
  "realName": "张三",
  "email": "student1@example.com",
  "status": 1
}
```

#### 2.3 更新用户
- **URL**: `/users/{id}`
- **Method**: `PUT`
- **权限**: ADMIN

#### 2.4 删除用户
- **URL**: `/users/{id}`
- **Method**: `DELETE`
- **权限**: ADMIN

#### 2.5 绑定角色
- **URL**: `/users/{id}/roles`
- **Method**: `POST`
- **权限**: ADMIN
- **请求体**: `[1, 2, 3]` (角色ID数组)

### 3. 课程管理

#### 3.1 课程列表
- **URL**: `/courses`
- **Method**: `GET`
- **权限**: 公开

#### 3.2 创建课程
- **URL**: `/courses`
- **Method**: `POST`
- **权限**: ADMIN
- **请求体**:
```json
{
  "courseCode": "CS001",
  "courseName": "Java程序设计",
  "courseType": "必修",
  "credits": 4.0,
  "description": "Java基础课程"
}
```

### 4. 教学班管理

#### 4.1 教学班列表
- **URL**: `/classes`
- **Method**: `GET`
- **权限**: 公开

#### 4.2 创建教学班
- **URL**: `/classes`
- **Method**: `POST`
- **权限**: ADMIN/TEACHER
- **请求体**:
```json
{
  "classCode": "CS001-01",
  "courseId": 1,
  "teacherId": 2,
  "capacity": 50,
  "semester": "2024-2025-1",
  "schedule": "周一 8:00-10:00"
}
```

### 5. 选课管理

#### 5.1 查看选课名单
- **URL**: `/classes/{id}/students`
- **Method**: `GET`
- **权限**: ADMIN/TEACHER

#### 5.2 选课
- **URL**: `/classes/{id}/enroll`
- **Method**: `POST`
- **权限**: STUDENT/ADMIN
- **请求体**:
```json
{
  "studentId": 3
}
```

#### 5.3 退课
- **URL**: `/classes/{id}/enroll`
- **Method**: `DELETE`
- **权限**: STUDENT/ADMIN
- **请求体**: 同选课

### 6. 成绩管理

#### 6.1 成绩列表
- **URL**: `/grades`
- **Method**: `GET`
- **权限**: ADMIN/TEACHER

#### 6.2 录入成绩
- **URL**: `/grades`
- **Method**: `POST`
- **权限**: ADMIN/TEACHER
- **请求体**:
```json
{
  "studentId": 3,
  "classId": 1,
  "usualScore": 85.0,
  "midtermScore": 80.0,
  "experimentScore": 90.0,
  "finalScore": 88.0
}
```
- **说明**: 综合成绩和等级会自动计算

#### 6.3 更新成绩
- **URL**: `/grades/{id}`
- **Method**: `PUT`
- **权限**: ADMIN/TEACHER

#### 6.4 按班级查询成绩
- **URL**: `/grades/class/{classId}`
- **Method**: `GET`
- **权限**: ADMIN/TEACHER

### 7. 统计分析

#### 7.1 班级成绩汇总
- **URL**: `/analytics/class/{classId}/summary`
- **Method**: `GET`
- **权限**: ADMIN/TEACHER
- **响应**:
```json
{
  "code": 0,
  "data": {
    "classId": 1,
    "className": "CS001-01",
    "totalStudents": 45,
    "averageScore": 82.5,
    "maxScore": 98.0,
    "minScore": 60.0,
    "passCount": 40,
    "passRate": 88.89
  }
}
```

#### 7.2 成绩分布统计
- **URL**: `/analytics/class/{classId}/distribution`
- **Method**: `GET`
- **权限**: ADMIN/TEACHER
- **响应**:
```json
{
  "code": 0,
  "data": {
    "classId": 1,
    "distribution": {
      "A": 10,
      "B": 20,
      "C": 10,
      "D": 5,
      "F": 0
    },
    "total": 45
  }
}
```

### 8. 个人中心

#### 8.1 获取当前用户信息
- **URL**: `/profile/me`
- **Method**: `GET`
- **权限**: 需登录

#### 8.2 修改密码
- **URL**: `/profile/password`
- **Method**: `PUT`
- **权限**: 需登录
- **请求体**:
```json
{
  "oldPassword": "old123",
  "newPassword": "new123"
}
```

### 9. 学生专用接口

#### 9.1 查看我的成绩
- **URL**: `/student/grades/my`
- **Method**: `GET`
- **权限**: STUDENT

#### 9.2 查看指定课程成绩
- **URL**: `/student/grades/class/{classId}`
- **Method**: `GET`
- **权限**: STUDENT

#### 9.3 查看我的选课
- **URL**: `/student/selections/my`
- **Method**: `GET`
- **权限**: STUDENT

### 10. 日志查询（需 ADMIN）

#### 10.1 登录日志
- **URL**: `/logs/login`
- **Method**: `GET`
- **权限**: ADMIN
- **参数**: `current=1&size=20`

#### 10.2 操作日志
- **URL**: `/logs/operation`
- **Method**: `GET`
- **权限**: ADMIN
- **参数**: `current=1&size=20`

### 11. 系统接口

#### 11.1 健康检查
- **URL**: `/health`
- **Method**: `GET`
- **权限**: 公开

## 使用示例

### 1. 登录获取 Token

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 2. 使用 Token 访问接口

```bash
curl -X GET http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 3. 创建课程

```bash
curl -X POST http://localhost:8080/api/v1/courses \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "courseCode": "CS001",
    "courseName": "Java程序设计",
    "courseType": "必修",
    "credits": 4.0
  }'
```

## Swagger UI

开发环境可通过 Swagger UI 查看和测试所有接口：

http://localhost:8080/swagger-ui.html
