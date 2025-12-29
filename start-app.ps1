#!/usr/bin/env pwsh
<#
.SYNOPSIS
    学生成绩管理系统后端 - 快速启动脚本
    
.DESCRIPTION
    这个脚本会设置正确的 Maven 路径并启动应用
    
.EXAMPLE
    .\start-app.ps1
#>

# Maven 路径配置
$MavenHome = "C:\javaproject\maven\apache-maven-3.9.10"
$MavenCmd = "$MavenHome\bin\mvn.cmd"

# 检查 Maven 是否存在
if (-not (Test-Path $MavenCmd)) {
    Write-Host "❌ 错误: Maven 未找到于: $MavenCmd" -ForegroundColor Red
    Write-Host "请检查 Maven 安装路径是否正确" -ForegroundColor Yellow
    Read-Host "按 Enter 退出"
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "学生成绩管理系统 - 启动应用" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 设置环境变量
$env:MAVEN_HOME = $MavenHome
$env:PATH = "$MavenHome\bin;$env:PATH"

Write-Host "✓ Maven 已配置: $MavenHome" -ForegroundColor Green
Write-Host ""

# 开始启动
Write-Host "正在启动应用..." -ForegroundColor Cyan
Write-Host "稍候，应用启动中，请勿关闭此窗口..." -ForegroundColor Yellow
Write-Host ""

# 启动应用
& $MavenCmd spring-boot:run

# 如果启动失败
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "❌ 应用启动失败！" -ForegroundColor Red
    Write-Host ""
    Write-Host "可能的原因：" -ForegroundColor Yellow
    Write-Host "  1. 数据库未启动或连接失败"
    Write-Host "  2. 端口 8080 已被占用"
    Write-Host "  3. 依赖下载失败"
    Write-Host ""
    Write-Host "请尝试以下命令调试：" -ForegroundColor Cyan
    Write-Host "  # 清理并重新编译"
    Write-Host "  & '$MavenCmd' clean compile -DskipTests"
    Write-Host ""
    Write-Host "  # 查看详细错误日志"
    Write-Host "  & '$MavenCmd' spring-boot:run -X"
    Write-Host ""
    Read-Host "按 Enter 退出"
    exit 1
}
