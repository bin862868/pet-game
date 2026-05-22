# 📱 宠物养成游戏 - 手机端使用完整指南

## 🎯 快速开始（3种方式）

### 方式 1: Windows 桌面版（✅ 已完成，推荐）

**文件位置**: `dist-electron-final-v3\宠物养成游戏 Setup 1.0.0.exe`

- ✅ 完全独立，无需任何环境
- ✅ 双击安装即可使用
- ✅ 包含前端 + 后端 + Java运行时 + 数据库
- ❌ 仅支持 Windows 电脑

**使用方法**:
1. 将安装包发给朋友
2. 对方双击安装
3. 运行应用，开始游戏！

---

### 方式 2: PWA 网页版（✅ 已配置，支持所有手机）

这是最简单的方式，手机浏览器访问即可，可以"添加到主屏幕"像 App 一样使用。

#### 步骤 1: 部署前端

**选项 A: 使用 Netlify（最简单，5分钟）**

1. 访问 https://www.netlify.com 并注册
2. 登录后的 Dashboard，找到 "Sites"
3. 将 `pet-game-ui/dist` 文件夹拖拽到上传区域
4. 获得网址，例如：`https://your-app-123456.netlify.app`

**选项 B: 使用 Vercel**

1. 访问 https://vercel.com 并注册
2. 点击 "New Project"
3. 导入 GitHub 仓库或直接上传 `dist` 文件夹
4. 获得网址

**选项 C: 使用 GitHub Pages**

1. 创建 GitHub 仓库
2. 将 `dist` 文件夹内容推送到 `gh-pages` 分支
3. 在 Settings -> Pages 中启用
4. 获得网址：`https://username.github.io/repo-name`

#### 步骤 2: 部署后端

后端需要单独部署，因为 PWA 只是前端。

**选项 A: Railway（推荐，免费）**

1. 访问 https://railway.app
2. 创建新项目
3. 上传整个项目（包含 `pom.xml`）
4. Railway 会自动识别为 Spring Boot 项目
5. 获得后端 URL，例如：`https://your-app.railway.app`

**选项 B: Render（免费）**

1. 访问 https://render.com
2. 创建新的 Web Service
3. 连接 GitHub 仓库
4. 配置构建命令：`./mvnw clean package`
5. 启动命令：`java -jar target/demo-0.0.1-SNAPSHOT.jar`

**选项 C: 本地测试（同一 WiFi）**

1. 在电脑上启动后端：
   ```bash
   cd c:\Users\Administrator\Desktop\demo
   npm run dev
   ```
2. 查看电脑 IP：
   ```bash
   ipconfig
   ```
3. 确保防火墙允许 8093 端口

#### 步骤 3: 配置前端 API 地址

在手机应用中：
1. 打开应用
2. 点击右上角 ⚙️ 设置按钮
3. 输入后端地址：
   - 云端部署：`https://your-backend.railway.app`
   - 本地测试：`http://192.168.x.x:8093`
4. 点击保存

#### 步骤 4: 手机访问

1. 在手机浏览器中打开前端网址
2. 点击浏览器菜单的"添加到主屏幕"
3. 应用会像原生 App 一样出现在桌面上
4. 打开应用，配置服务器地址
5. 开始游戏！

---

### 方式 3: Android APK（⚠️ 需要 Android Studio）

如果你想要真正的 APK 文件，需要安装 Android Studio。

#### 前提条件

1. 下载并安装 Android Studio: https://developer.android.com/studio
2. 安装 Android SDK（Android Studio 会自动提示）

#### 构建步骤

```bash
cd c:\Users\Administrator\Desktop\demo\pet-game-ui

# 同步代码到 Android 项目
npx cap sync android

# 用 Android Studio 打开项目
npx cap open android
```

在 Android Studio 中：
1. 等待 Gradle 同步完成
2. 点击菜单：Build → Build Bundle(s) / APK(s) → Build APK
3. 等待构建完成
4. APK 文件位置：`android/app/build/outputs/apk/debug/app-debug.apk`

#### 安装到手机

1. 将 APK 文件发送到手机
2. 在手机上允许"安装未知来源应用"
3. 点击 APK 文件安装
4. 打开应用，配置服务器地址
5. 开始游戏！

---

## 🔧 本地局域网测试（最快验证）

如果你想快速在手机上测试，不需要部署到云端：

### 步骤 1: 启动后端

双击运行或命令行启动：
```bash
cd c:\Users\Administrator\Desktop\demo
npm run dev
```

### 步骤 2: 启动前端服务器

我已经创建了快捷脚本，双击运行：
```
start-mobile-server.bat
```

或者手动运行：
```bash
cd c:\Users\Administrator\Desktop\demo\pet-game-ui
npm run dev -- --host
```

脚本会显示你的 IP 地址，例如：`192.168.1.100`

### 步骤 3: 手机访问

确保手机和电脑在同一 WiFi 网络下，在手机浏览器中输入：
```
http://192.168.1.100:5173
```

### 步骤 4: 配置服务器地址

1. 在手机上打开应用
2. 点击 ⚙️ 设置
3. 输入：`http://192.168.1.100:8093`（替换为你的实际 IP）
4. 保存

### 注意事项

- 电脑和手机必须在同一 WiFi
- 确保 Windows 防火墙允许 5173 和 8093 端口
- 这种方式只适合测试，不适合正式发布

---

## 💡 推荐方案对比

| 方案 | 难度 | 适用场景 | 优点 | 缺点 |
|------|------|----------|------|------|
| Windows 桌面版 | ⭐ | 电脑用户 | 完全独立，开箱即用 | 仅支持 Windows |
| PWA + 云端部署 | ⭐⭐ | 所有手机 | 跨平台，易分享 | 需要部署后端 |
| Android APK | ⭐⭐⭐⭐ | Android 手机 | 原生体验 | 需要 Android Studio |
| 局域网测试 | ⭐ | 快速验证 | 无需部署 | 仅限内网 |

---

## 🎯 我的建议

**对于个人使用和分享给朋友：**

1. **电脑用户**：直接发送 Windows 安装包
   - 文件：`dist-electron-final-v3\宠物养成游戏 Setup 1.0.0.exe`
   - 大小：284MB
   - 优势：零配置，双击就能用

2. **手机用户**：使用 PWA 方案
   - 前端部署到 Netlify（免费，5分钟）
   - 后端部署到 Railway（免费，10分钟）
   - 分享网址给朋友
   - 朋友在手机浏览器打开，添加到主屏幕

**这样可以覆盖所有平台（Windows、iOS、Android），而且不需要复杂的开发环境。**

---

## ❓ 常见问题

### Q: 为什么手机版需要配置服务器地址？
A: 因为手机和后端不在同一台设备上，需要知道后端在哪里。

### Q: 可以把后端也打包进 APK 吗？
A: 可以，但需要修改架构，让 Android 应用内置 Spring Boot 服务。这需要额外的开发工作。

### Q: PWA 和原生 App 有什么区别？
A: PWA 本质是网页，但可以像 App 一样使用。功能上几乎一样，只是不能访问某些原生硬件功能（如蓝牙、NFC等）。对于你的游戏来说，PWA 完全够用。

### Q: 哪种方式最好？
A: 
- 如果只给电脑用户：Windows 桌面版最好
- 如果要支持手机：PWA + 云端部署最好
- 如果要发布到应用商店：需要真正的 APK

---

## 📞 需要帮助？

如果在部署过程中遇到问题，可以：
1. 检查浏览器控制台是否有错误
2. 确认后端服务是否正常运行
3. 确认网络连接是否正常
4. 检查防火墙设置

祝使用愉快！🎮
