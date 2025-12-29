# 更新日志

## [1.0.0] - 2025-12-08

### 新增功能

#### 核心功能
- ✅ 用户认证与授权（JWT）
- ✅ 用户、角色、权限管理（RBAC）
- ✅ 课程与教学班管理
- ✅ 选课管理（容量控制、冲突检测）
- ✅ 成绩管理（自动计算综合成绩和等级）

#### 扩展功能
- ✅ 统计分析（班级汇总、成绩分布、学生趋势）
- ✅ 日志审计（登录日志、操作日志 AOP）
- ✅ 个人中心（用户信息、密码修改）
- ✅ 学生专用接口（查看成绩、查看选课）
- ✅ 健康检查接口

#### 基础设施
- ✅ 统一响应格式（ApiResponse）
- ✅ 统一异常处理（GlobalExceptionHandler）
- ✅ 响应码枚举（ResponseCode）
- ✅ 分页支持（MyBatis Plus）
- ✅ 数据脱敏（UserVO）
- ✅ CORS 跨域配置
- ✅ Swagger/OpenAPI 文档

#### 测试与部署
- ✅ MockMvc 集成测试示例
- ✅ Docker 支持（Dockerfile、docker-compose.yml）
- ✅ 多环境配置（dev、prod）
- ✅ 完整文档（README、API 文档、部署指南）

### 技术栈

- Spring Boot 3.3.4
- MyBatis Plus 3.5.7
- Spring Security + JWT
- MySQL 8.0
- Redis 7.x（可选）
- Swagger/OpenAPI
- Docker

### 已知问题

- 无

### 后续计划

- [ ] 添加文件上传功能
- [ ] 添加数据导出功能（Excel）
- [ ] 添加更多统计报表
- [ ] 性能优化（缓存、索引）
- [ ] 单元测试覆盖率提升
