# 校园食光 · 一键启动（PowerShell 版，UTF-8 安全）
$ErrorActionPreference = "Continue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = $PSScriptRoot

Write-Host ""
Write-Host "======================================"
Write-Host "  校园食光 · 一键启动"
Write-Host "  前端 5173  后端 8080"
Write-Host "======================================"
Write-Host ""

# ① 检查依赖
$npmCmd = Get-Command npm.cmd -ErrorAction SilentlyContinue
$mvnCmd = Get-Command mvn.cmd -ErrorAction SilentlyContinue

if (-not $npmCmd) { Write-Host "  [错误] 找不到 npm.cmd，请装 Node.js" -ForegroundColor Red; Read-Host "按回车退出"; exit 1 }
Write-Host "  [OK] npm 可用" -ForegroundColor Green

if (-not $mvnCmd) { Write-Host "  [错误] 找不到 mvn.cmd，请装 Maven" -ForegroundColor Red; Read-Host "按回车退出"; exit 1 }
Write-Host "  [OK] mvn 可用" -ForegroundColor Green

if (-not (Test-Path "$root\frontend\package.json")) { Write-Host "  [错误] frontend\package.json 不存在" -ForegroundColor Red; Read-Host "按回车退出"; exit 1 }
Write-Host "  [OK] 前端目录 OK" -ForegroundColor Green

if (-not (Test-Path "$root\pom.xml")) { Write-Host "  [错误] pom.xml 不存在" -ForegroundColor Red; Read-Host "按回车退出"; exit 1 }
Write-Host "  [OK] 后端 pom.xml OK" -ForegroundColor Green

# ② 释放可能被之前启动占着的端口
Write-Host "  [清端口] 检查 5173/8080 ..." -ForegroundColor Yellow
foreach ($port in 5173, 8080) {
  $listeners = netstat -ano | Select-String ":$port " | Select-String "LISTENING"
  foreach ($line in $listeners) {
    $pid = ($line.ToString() -split '\s+')[-1]
    if ($pid -match '^\d+$' -and $pid -ne $PID) {
      try { Stop-Process -Id $pid -Force -ErrorAction Stop; Write-Host "    杀 PID $pid (端口 $port)" -ForegroundColor Yellow } catch {}
    }
  }
}

# ③ 启动前端（新开窗口）
Write-Host ""
Write-Host "  启动前端..."
$frontendDir = Join-Path $root "frontend"
Start-Process powershell -WorkingDirectory $frontendDir -ArgumentList @(
  "-NoExit",
  "-Command",
  "Write-Host '=== 校园食光 前端 ===' -ForegroundColor Cyan; Write-Host '启动中...'; npm.cmd run dev"
)

# ④ 启动后端（新开窗口）
Write-Host "  启动后端..."
Start-Process powershell -WorkingDirectory $root -ArgumentList @(
  "-NoExit",
  "-Command",
  "Write-Host '=== 校园食光 后端 ===' -ForegroundColor Cyan; Write-Host '启动中...'; mvn.cmd spring-boot:run"
)

Write-Host ""
Write-Host "======================================" -ForegroundColor Green
Write-Host "  已弹出两个新窗口！" -ForegroundColor Green
Write-Host "  等后端显示启动横幅后" -ForegroundColor Green
Write-Host "  浏览器打开 http://localhost:5173/" -ForegroundColor Green
Write-Host "======================================" -ForegroundColor Green
Write-Host ""
Write-Host "  关闭 = 直接关掉那两个黑窗口"
Write-Host ""
Read-Host "按回车关闭此窗口"
