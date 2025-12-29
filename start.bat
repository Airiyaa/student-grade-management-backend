@echo off
REM 学生成绩管理系统后端 - 快速启动脚本 v2
REM 自动检测并启动应用

setlocal enabledelayedexpansion

echo.
echo ========================================
echo 学生成绩管理系统后端 - 启动脚本
echo ========================================
echo.

cd /d "%~dp0"

REM 设置 JAR 路径
set JAR_PATH=%~dp0target\sgm-backend-0.0.1-SNAPSHOT.jar

echo [1/3] 检查 JAR 文件...
if not exist "%JAR_PATH%" (
    echo [错误] JAR 文件不存在: %JAR_PATH%
    echo.
    echo 请先构建项目，运行以下命令:
    echo   C:\javaproject\maven\apache-maven-3.9.10\bin\mvn.cmd clean package -DskipTests
    echo.
    pause
    exit /b 1
)
echo [✓] JAR 文件已找到

echo.
echo [2/3] 检查端口...
netstat -ano | find ":8080" >nul 2>&1
if !errorlevel! equ 0 (
    echo [警告] 端口 8080 被占用，尝试使用端口 8081
    set PORT=8081
) else (
    set PORT=8080
)
echo [✓] 将使用端口 !PORT!

echo.
echo [3/3] 启动应用...
echo.
java -jar "%JAR_PATH%" --server.port=!PORT!

if !errorlevel! neq 0 (
    echo.
    echo [错误] 启动失败！
    echo.
    pause
    exit /b 1
)

    pause
    exit /b 1
)

echo Maven 已找到，开始启动应用...
echo.
echo 应用将在 http://localhost:8080 启动
echo Swagger UI: http://localhost:8080/swagger-ui.html
echo.
echo 按 Ctrl+C 停止应用
echo ========================================
echo.

mvn spring-boot:run

pause

