# 📱 宠物养成游戏 - 手机端使用指南

## ✅ 已完成配置

项目已配置为 **PWA（渐进式 Web 应用）**，可以通过以下方式在手机上使用：

## 🚀 方案一：部署到服务器（推荐）

### 步骤 1: 构建前端

```bash
cd c:\Users\Administrator\Desktop\demo\pet-game-ui
npm run build
```

构建后的文件在 `dist` 目录。

### 步骤 2: 部署到任意 Web 服务器

你可以将 `dist` 目录的内容部署到：
- GitHub Pages（免费）
- Netlify（免费）
- Vercel（免费）
- 任何支持静态文件的 Web 服务器

### 步骤 3: 手机访问

1. 在手机浏览器中打开部署的网址
2. 点击浏览器的"添加到主屏幕"选项
3. 应用会像原生 App 一样安装在手机上

## 🌐 方案二：局域网访问（测试用）

### 步骤 1: 启动后端服务

确保后端在电脑上运行：
```bash
cd c:\Users\Administrator\Desktop\demo
npm run dev
```

### 步骤 2: 查看电脑 IP 地址

```bash
ipconfig
```

找到类似 `192.168.x.x` 的内网 IP。

### 步骤 3: 修改前端 API 地址

在前端代码中，将 API 地址改为电脑的 IP：
```javascript
const API_BASE = 'http://192.168.x.x:8093'
```

或者在应用中点击 ⚙️ 设置按钮输入。

### 步骤 4: 启动前端开发服务器

```bash
cd c:\Users\Administrator\Desktop\demo\pet-game-ui
npm run dev -- --host
```

### 步骤 5: 手机访问

在手机浏览器中输入：
```
http://192.168.x.x:5173
```

## 📲 方案三：使用 Capacitor 打包 APK（需要 Android Studio）

如果你想要真正的 APK 文件：

### 前提条件

1. 安装 Android Studio
2. 配置 Android SDK

### 构建步骤

```bash
cd c:\Users\Administrator\Desktop\demo\pet-game-ui

# 同步到 Android 项目
npx cap sync android

# 使用 Android Studio 打开
npx cap open android

# 在 Android Studio 中：
# Build -> Build Bundle(s) / APK(s) -> Build APK
```

APK 文件位置：
```
android/app/build/outputs/apk/debug/app-debug.apk
```

## ⚙️ 配置后端服务器地址

无论使用哪种方案，都需要配置后端服务器地址：

1. 打开应用
2. 点击右上角 ⚙️ 设置按钮
3. 输入后端服务器地址，例如：
   - 本地测试：`http://192.168.1.100:8093`
   - 云服务器：`https://your-domain.com`
4. 点击保存

## 💡 推荐方案

**对于个人使用和分享，最简单的方式是：**

1. **Windows 桌面版**（已完成）
   - 位置：`dist-electron-final-v3\宠物养成游戏 Setup 1.0.0.exe`
   - 直接发给别人安装即可

2. **手机版 PWA**
   - 将前端部署到免费的云平台（Netlify/Vercel）
   - 后端也部署到云平台（Railway/Render）
   - 用户通过浏览器访问，添加到主屏幕

这样可以避免复杂的 Android 开发和打包流程，同时支持所有平台（iOS、Android）。

## 🔧 快速部署到 Netlify（5分钟）

1. 注册 Netlify: https://www.netlify.com
2. 将 `pet-game-ui/dist` 文件夹拖拽到 Netlify  dashboard
3. 获得一个网址，例如：`https://your-app.netlify.app`
4. 在手机浏览器中打开这个网址
5. 点击"添加到主屏幕"

完成！
