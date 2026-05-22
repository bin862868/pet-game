@echo off
chcp 65001 >nul
echo ========================================
echo   宠物养成游戏 - 开发模式启动
echo ========================================
echo.

echo 正在启动 Electron 应用...
echo 提示: 请确保前端开发服务器已在运行 (npm run dev)
echo.

start "" npm run dev

echo ✅ Electron 已启动
pause
