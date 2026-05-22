@echo off
chcp 65001 >nul
echo ========================================
echo   Android APK 自动构建脚本
echo ========================================
echo.

:: 检查 Java
echo [1/5] 检查 Java 环境...
java -version 2>nul
if %errorlevel% neq 0 (
    echo ❌ 未找到 Java，请先安装 JDK 17
    pause
    exit /b 1
)
echo ✅ Java 已安装
echo.

:: 检查 Android SDK
echo [2/5] 检查 Android SDK...
if not exist "%LOCALAPPDATA%\Android\Sdk" (
    echo ⚠️  未检测到 Android SDK
    echo.
    echo 请选择安装方式：
    echo 1. 下载 Android Command Line Tools（推荐）
    echo 2. 安装完整的 Android Studio
    echo.
    set /p choice="请输入选择 (1/2): "
    
    if "%choice%"=="1" (
        echo.
        echo 正在下载 Android Command Line Tools...
        echo 请访问: https://developer.android.com/studio#command-tools
        echo 下载后解压到: %%LOCALAPPDATA%%\Android\Sdk
        echo.
        pause
    ) else (
        echo.
        echo 请访问: https://developer.android.com/studio
        echo 下载并安装 Android Studio
        echo.
        pause
    )
    exit /b 1
)
echo ✅ Android SDK 已安装
echo.

:: 设置环境变量
echo [3/5] 配置环境变量...
set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "PATH=%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\build-tools\34.0.0;%PATH%"
echo ✅ 环境变量已配置
echo.

:: 同步 Capacitor
echo [4/5] 同步前端代码到 Android 项目...
cd pet-game-ui
call npm run build
if %errorlevel% neq 0 (
    echo ❌ 前端构建失败
    pause
    exit /b 1
)

call npx cap sync android
if %errorlevel% neq 0 (
    echo ❌ Capacitor 同步失败
    pause
    exit /b 1
)
echo ✅ 代码同步完成
echo.

:: 构建 APK
echo [5/5] 开始构建 APK...
cd android
call gradlew.bat assembleDebug
if %errorlevel% neq 0 (
    echo ❌ APK 构建失败
    echo.
    echo 可能的原因：
    echo 1. Android SDK 未正确安装
    echo 2. 缺少必要的 Android Platform
    echo.
    echo 请运行以下命令安装必要的组件：
    echo sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
    pause
    exit /b 1
)

echo.
echo ========================================
echo   ✅ APK 构建成功！
echo ========================================
echo.
echo APK 文件位置:
echo pet-game-ui\android\app\build\outputs\apk\debug\app-debug.apk
echo.
echo 可以将此文件发送到手机安装
echo.
pause
