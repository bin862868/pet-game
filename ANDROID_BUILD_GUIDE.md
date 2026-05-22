# 宠物养成游戏 - Android APK 打包指南

## 📱 当前状态

✅ 前端已配置好 Capacitor
✅ Android 项目已生成
✅ 支持动态配置服务器地址

## 🔧 需要完成的步骤

### 步骤 1: 安装 Android Studio

1. 下载 Android Studio: https://developer.android.com/studio
2. 安装时选择以下组件：
   - Android SDK
   - Android SDK Platform-Tools
   - Android Virtual Device (可选)

### 步骤 2: 配置环境变量

在系统环境变量中添加：
```
ANDROID_HOME = C:\Users\你的用户名\AppData\Local\Android\Sdk
PATH 添加: %ANDROID_HOME%\platform-tools
           %ANDROID_HOME%\tools
           %ANDROID_HOME%\build-tools\最新版本
```

### 步骤 3: 构建 APK

在项目目录执行：
```bash
cd c:\Users\Administrator\Desktop\demo\pet-game-ui

# 打开 Android Studio 项目
npx cap open android

# 或者直接用命令行构建（需要先配置好 Gradle）
cd android
.\gradlew assembleDebug
```

### 步骤 4: 获取 APK 文件

构建完成后，APK 文件位于：
```
pet-game-ui/android/app/build/outputs/apk/debug/app-debug.apk
```

## 🌐 后端服务器配置

由于手机无法访问电脑的 localhost，你需要：

### 方案 A: 使用内网 IP（推荐用于测试）

1. 查看电脑的内网 IP：
   ```bash
   ipconfig
   ```
   找到类似 `192.168.x.x` 的地址

2. 确保防火墙允许 8093 端口访问

3. 在手机应用中点击 ⚙️ 设置按钮，输入：
   ```
   http://192.168.x.x:8093
   ```

### 方案 B: 部署到云服务器（推荐用于正式发布）

1. 将 Spring Boot 后端部署到云服务器
2. 在手机应用中输入服务器域名或 IP

### 方案 C: 使用 ngrok 内网穿透（临时测试）

1. 下载 ngrok: https://ngrok.com
2. 运行：
   ```bash
   ngrok http 8093
   ```
3. 复制生成的 URL，在手机中输入

## 📝 使用说明

1. 安装 APK 到手机
2. 打开应用
3. 点击右上角 ⚙️ 设置按钮
4. 输入后端服务器地址
5. 点击保存
6. 开始游戏！

## ⚠️ 注意事项

1. **数据库问题**：当前使用 H2 数据库，数据保存在服务器端
2. **网络连接**：手机和服务器必须在同一网络或可互相访问
3. **安全性**：生产环境建议使用 HTTPS

## 🎯 快速测试（无需 Android Studio）

如果你想快速测试，可以使用以下方式：

### 方法 1: 使用浏览器
1. 在手机浏览器中打开前端页面
2. 配置服务器地址
3. 直接访问

### 方法 2: 使用 Expo Go（需要改造为 React Native）
这需要重新开发，不推荐

## 💡 建议

对于个人使用和分享，最简单的方案是：
1. 保持当前的 Windows 桌面版（已完成）
2. 如果需要手机版，将后端部署到免费的云平台（如 Railway、Render）
3. 手机通过浏览器访问或使用 PWA（渐进式 Web 应用）

这样可以避免复杂的 Android 开发和打包流程。
