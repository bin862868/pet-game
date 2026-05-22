@echo off
chcp 65001 >nul
echo ========================================
echo   宠物养成游戏 - 手机端测试服务器
echo ========================================
echo.

:: 获取本机 IP 地址
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4"') do (
    set IP=%%a
    goto :found
)
:found
set IP=%IP:~1%

echo 本机 IP 地址: %IP%
echo.
echo 请在手机浏览器中访问:
echo http://%IP%:5173
echo.
echo 按 Ctrl+C 停止服务器
echo.
echo ========================================
echo.

cd pet-game-ui
npm run dev -- --host
