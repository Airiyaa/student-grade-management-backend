#!/usr/bin/env pwsh
<#
.SYNOPSIS
    Project Build Fix Script
    Automatically fixes compilation issues
#>

$MavenHome = "C:\javaproject\maven\apache-maven-3.9.10"
$MavenCmd = "$MavenHome\bin\mvn.cmd"

if (-not (Test-Path $MavenCmd)) {
    Write-Host "ERROR: Maven not found at: $MavenCmd" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Student Grade Management System" -ForegroundColor Cyan
Write-Host "Build Fix Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set Maven environment
$env:MAVEN_HOME = $MavenHome
$env:PATH = "$MavenHome\bin;$env:PATH"

Write-Host "[1/3] Checking Maven installation..." -ForegroundColor Cyan
& $MavenCmd -version 2>&1 | Select-Object -First 3
Write-Host ""

Write-Host "[2/3] Cleaning build artifacts..." -ForegroundColor Cyan
& $MavenCmd clean
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Clean failed" -ForegroundColor Red
    exit 1
}
Write-Host ""

Write-Host "[3/3] Compiling project..." -ForegroundColor Cyan
& $MavenCmd clean compile -U -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Compilation failed" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "Build Fix Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "To start the application, run:" -ForegroundColor Cyan
Write-Host "  .\start-app.ps1" -ForegroundColor Yellow
Write-Host ""

$confirm = Read-Host "Start application now? (y/n)"
if ($confirm -eq 'y' -or $confirm -eq 'Y') {
    & $MavenCmd spring-boot:run
}
