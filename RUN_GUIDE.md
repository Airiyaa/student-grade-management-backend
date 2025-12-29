# 🚀 项目启动指南 - 已完全修复

## ✅ 问题已解决！

你的项目现已成功启动并运行！

---

## 📊 启动状态

```
✓ Java 17.0.15 - 正常
✓ Spring Boot 3.2.12 - 运行中
✓ Tomcat 10.1.33 - 监听端口 8080
✓ MyBatis Plus 3.5.7 - 已初始化
✓ 应用启动时间: 5.5 秒
```

---

## 🌐 访问应用

启动成功后，可以访问以下 URL：

| 功能 | URL | 说明 |
|-----|-----|-----|
| **Swagger UI** | http://localhost:8080/swagger-ui.html | API 文档和测试工具（推荐使用） |
| **API Docs** | http://localhost:8080/v3/api-docs | OpenAPI 3.0 规范文档（JSON格式） |
| **健康检查** | http://localhost:8080/api/v1/health | 应用健康状态（需要登录认证） |

**注意**：
- `/v3/api-docs` 返回的是 JSON 格式的 OpenAPI 规范，这是正常的！
- 大部分接口需要登录认证，直接访问会返回 401 错误
- 推荐使用 **Swagger UI** 来测试所有接口（有可视化界面）

---

## 🎯 快速启动方式

### 方式 1: 使用 JAR 文件（推荐，最快）

```powershell
java -jar "C:\Users\hz\Desktop\学生成绩管理系统的后端开发\backend\target\sgm-backend-0.0.1-SNAPSHOT.jar"
```

**优点**: 
- 最快的启动方式
- 不需要 Maven
- 适合生产环境

### 方式 2: 使用 Maven 命令

```powershell
cd "C:\Users\hz\Desktop\学生成绩管理系统的后端开发\backend"
& "C:\javaproject\maven\apache-maven-3.9.10\bin\mvn.cmd" spring-boot:run
```

**注意**: 首次运行需要下载依赖，会比较慢

### 方式 3: 使用 PowerShell 启动脚本

```powershell
cd "C:\Users\hz\Desktop\学生成绩管理系统的后端开发\backend"
.\start-app.ps1
```

---

## 🔧 解决的问题

| 问题 | 原因 | 解决方案 |
|-----|-----|--------|
| `ExceptionInInitializerError` | Lombok 1.18.36 与 Java 17 不兼容 | 更新到 1.18.30 ✓ |
| `TypeTag :: UNKNOWN` | Maven 编译插件版本过新 | 降级到 3.11.0 ✓ |
| `mvn: 无法将"mvn"项识别为命令` | Maven 不在 PATH 中 | 使用完整路径 ✓ |
| `No main manifest attribute` | 普通 JAR 没有主类 | 配置 Spring Boot 插件重新打包 ✓ |
| `Port 8080 already in use` | 端口被占用 | 停止占用端口的进程 ✓ |

---

## 📝 重要修改

### 1. pom.xml

**Lombok 版本**:
```xml
<lombok.version>1.18.30</lombok.version>
```

**Maven 编译插件**:
```xml
<version>3.11.0</version>
<arg>--add-modules</arg>
<arg>jdk.compiler</arg>
```

**Spring Boot Maven 插件** (添加 repackage):
```xml
<executions>
    <execution>
        <goals>
            <goal>repackage</goal>
        </goals>
    </execution>
</executions>
```

### 2. 新创建的脚本

- `start-app.ps1` - PowerShell 启动脚本
- `build.ps1` - 编译和修复脚本
- `profile.ps1` - 环境配置脚本

### 3. 新创建的文档

- `FIX_SUMMARY.md` - 修复总结
- `TROUBLESHOOTING.md` - 详细故障排查
- `DIAGNOSTIC.md` - 诊断工具和命令
- `RUN_GUIDE.md` - 此启动指南

---

## 🛑 停止应用

### 方式 1: 按 Ctrl + C

在运行应用的 PowerShell 窗口中按 `Ctrl + C`

### 方式 2: 停止进程

```powershell
Stop-Process -Name java -Force
```

### 方式 3: 通过端口停止

```powershell
$process = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess
Stop-Process -Id $process -Force
```

---

## 🔄 重建应用

如果需要重新编译和打包：

```powershell
cd "C:\Users\hz\Desktop\学生成绩管理系统的后端开发\backend"
& "C:\javaproject\maven\apache-maven-3.9.10\bin\mvn.cmd" clean package -DskipTests
```

这会在 `target/` 目录中生成新的 JAR 文件。

---

## 🐛 常见问题

### Q1: 应用启动后无法连接数据库

**A:** 检查 `application-dev.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/your_db_name
    username: root
    password: your_password
```

确保 MySQL 服务已启动。

### Q2: Swagger UI 访问失败

**A:** 确认应用已成功启动，查看日志输出中是否有错误。

### Q3: 端口 8080 仍然被占用

**A:** 使用以下命令找到并停止占用进程：
```powershell
netstat -ano | Select-String ":8080"
Stop-Process -Id <PID> -Force
```

### Q4: 需要修改端口

**A:** 在 `application.yml` 中修改：
```yaml
server:
  port: 8081
```

---

## 📞 获取帮助

查看相关文档了解更多信息：

- `README.md` - 项目概述
- `QUICK_START.md` - 快速开始
- `TROUBLESHOOTING.md` - 详细故障排查
- `DIAGNOSTIC.md` - 诊断工具
- `PROJECT_SUMMARY.md` - 项目总结

---

## ✨ 项目运行成功标志

当看到以下输出时，表示应用已成功启动：

```
o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port 8080 (http) with context path ''
com.xx.sgm.StudentGradeApplication       : Started StudentGradeApplication in X.XXX seconds
```

---

**最后更新**: 2025-12-09  
**状态**: ✅ 运行正常  
**下一步**: 访问 http://localhost:8080/swagger-ui.html 测试 API
