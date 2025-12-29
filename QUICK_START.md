# 快速启动指南

## 方式一：使用 Maven 命令行（推荐）

### 前提条件
- 已安装 JDK 17+
- 已安装 Maven 3.9+
- MySQL 数据库已创建并初始化

### 启动步骤

1. **打开命令行/终端**，进入项目目录：
```bash
cd C:\Users\hz\Desktop\学生成绩管理系统的后端开发\backend
```

2. **启动应用**：
```bash
mvn spring-boot:run
```

3. **等待启动完成**，看到类似以下输出表示启动成功：
```
Started StudentGradeApplication in X.XXX seconds
```

4. **访问应用**：
- Swagger UI: http://localhost:8080/swagger-ui.html
- 健康检查: http://localhost:8080/api/v1/health

## 方式二：使用 IDE（IntelliJ IDEA / Eclipse）

### IntelliJ IDEA

1. 打开项目：`File` -> `Open` -> 选择 `backend` 文件夹
2. 等待 Maven 依赖下载完成
3. 找到 `src/main/java/com/xx/sgm/StudentGradeApplication.java`
4. 右键点击 -> `Run 'StudentGradeApplication'`

### Eclipse

1. 导入项目：`File` -> `Import` -> `Existing Maven Projects`
2. 选择 `backend` 文件夹
3. 找到 `StudentGradeApplication.java`
4. 右键点击 -> `Run As` -> `Java Application`

## 方式三：使用编译后的 JAR 文件

1. **编译项目**：
```bash
cd backend
mvn clean package
```

2. **运行 JAR**：
```bash
java -jar target/sgm-backend-0.0.1-SNAPSHOT.jar
```

## 方式四：使用启动脚本（Windows）

双击运行 `start.bat` 文件

## 验证启动成功

### 1. 检查日志
启动成功后，日志中应该看到：
- `Started StudentGradeApplication`
- `Tomcat started on port(s): 8080`

### 2. 访问健康检查接口
浏览器访问：http://localhost:8080/api/v1/health

应该返回：
```json
{
  "code": 0,
  "message": "操作成功",
  "data": {
    "status": "UP",
    "timestamp": "2025-12-08T...",
    "service": "学生成绩管理系统后端"
  }
}
```

### 3. 访问 Swagger UI
浏览器访问：http://localhost:8080/swagger-ui.html

## 默认账号

- **用户名**：`admin`
- **密码**：`admin123`

## 常见问题

### 1. 端口 8080 被占用

**解决方案**：
- 修改 `application-dev.yml` 中的 `server.port`
- 或关闭占用 8080 端口的其他程序

### 2. 数据库连接失败

**检查项**：
- MySQL 服务是否启动
- 数据库 `sgm` 是否已创建
- `application-dev.yml` 中的数据库配置是否正确
- 用户名密码是否正确

### 3. Maven 依赖下载慢

**解决方案**：
- 配置国内镜像源（阿里云 Maven 镜像）
- 或使用 VPN

### 4. 找不到 Maven 命令

**解决方案**：
- 安装 Maven 并添加到 PATH 环境变量
- 或使用 IDE 直接运行

## 停止应用

- **命令行**：按 `Ctrl + C`
- **IDE**：点击停止按钮

## 下一步

启动成功后：
1. 访问 Swagger UI 测试接口
2. 使用默认账号登录获取 Token
3. 测试各个功能模块

