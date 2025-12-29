# 部署指南

## 环境要求

- JDK 17+
- Maven 3.9+
- MySQL 8.0+
- Redis 7.x（可选）

## 部署步骤

### 1. 数据库准备

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE sgm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 执行建表脚本
mysql -u root -p sgm < sql/schema.sql

# 执行初始化数据脚本
mysql -u root -p sgm < sql/init_data.sql
```

### 2. 配置文件

修改 `src/main/resources/application-dev.yml`：
- 数据库连接信息
- Redis 连接信息（如使用）
- JWT 密钥（**必须修改为强密钥**）

### 3. 构建项目

```bash
mvn clean package -DskipTests
```

### 4. 运行

**开发环境：**
```bash
java -jar target/sgm-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

**生产环境：**
```bash
java -jar target/sgm-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

### 5. Docker 部署（可选）

创建 `Dockerfile`：
```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/sgm-backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

构建和运行：
```bash
docker build -t sgm-backend .
docker run -d -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=yourpassword \
  -e JWT_SECRET=your-secret-key \
  sgm-backend
```

## 默认账号

- 用户名：`admin`
- 密码：`admin123`

**首次登录后请立即修改密码！**

## 健康检查

访问：`http://localhost:8080/swagger-ui.html`（开发环境）

## 注意事项

1. 生产环境请关闭 Swagger：设置 `springdoc.api-docs.enabled=false`
2. JWT 密钥必须使用强密钥（至少 32 字符）
3. 数据库密码不要使用默认值
4. 建议配置日志轮转和备份策略
