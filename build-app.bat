@echo off
chcp 65001 >nul
echo ========================================
echo   宠物养成游戏 - 桌面应用打包工具
echo ========================================
echo.

echo [1/4] 检查 Node.js...
node --version >nul 2>&1
if errorlevel 1 (
    echo ❌ 未检测到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)
echo ✅ Node.js 已安装

echo.
echo [2/4] 安装依赖...
call npm install
if errorlevel 1 (
    echo ❌ 依赖安装失败
    pause
    exit /b 1
)
echo ✅ 依赖安装完成

echo.
echo [3/4] 构建前端...
cd pet-game-ui
call npm run build
if errorlevel 1 (
    echo ❌ 前端构建失败
    pause
    exit /b 1
)
cd ..
echo ✅ 前端构建完成

echo.
echo [4/4] 构建后端 JAR 包...
cd demo
call .\mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo ❌ 后端构建失败
    pause
    exit /b 1
)
cd ..
echo ✅ 后端构建完成

echo.
echo ========================================
echo   开始打包 Windows 应用...
echo ========================================
echo.
call npm run build:win

if errorlevel 1 (
    echo.
    echo ❌ 打包失败，请查看错误信息
) else (
    echo.
    echo ========================================
    echo   ✅ 打包成功！
    echo   安装包位置: dist-electron\
    echo ========================================
)

pause
