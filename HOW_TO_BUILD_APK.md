# 📱 如何构建 Android APK

## 🎯 三种构建方式

### 方式 1: GitHub Actions 自动构建（✅ 推荐，最简单）

**优点**：
- ✅ 无需安装 Android Studio
- ✅ 无需配置 Android SDK
- ✅ 自动构建，云端完成
- ✅ 每次推送代码自动生成 APK

**步骤**：

1. **将代码推送到 GitHub**
   ```bash
   cd c:\Users\Administrator\Desktop\demo
   
   # 初始化 Git（如果还没有）
   git init
   
   # 添加所有文件
   git add .
   
   # 提交
   git commit -m "Initial commit"
   
   # 创建 GitHub 仓库并推送
   git remote add origin https://github.com/你的用户名/你的仓库名.git
   git push -u origin main
   ```

2. **GitHub Actions 会自动构建**
   - 访问你的 GitHub 仓库
   - 点击 "Actions" 标签
   - 你会看到构建任务正在运行
   - 等待 5-10 分钟

3. **下载 APK**
   - 构建完成后，在 Actions 页面点击最新的构建
   - 在 "Artifacts" 部分下载 `app-debug.apk`
   - 或者在 "Releases" 中下载

**触发手动构建**：
- 在 GitHub 仓库的 Actions 页面
- 点击 "Build Android APK"
- 点击 "Run workflow" 按钮

---

### 方式 2: 本地构建（需要安装 Android SDK）

如果你想在本地构建，需要先安装 Android SDK。

#### 步骤 1: 安装 Android Command Line Tools

1. 访问：https://developer.android.com/studio#command-tools
2. 下载 "Command line tools only"
3. 解压到：`%LOCALAPPDATA%\Android\Sdk`

目录结构应该是：
```
%LOCALAPPDATA%\Android\Sdk\
  ├── cmdline-tools\
  │   └── latest\
  ├── platform-tools\
  ├── build-tools\
  └── platforms\
```

#### 步骤 2: 安装必要的组件

打开命令行，运行：
```bash
cd %LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest\bin

# 接受许可证
sdkmanager --licenses

# 安装必要组件
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```

#### 步骤 3: 运行构建脚本

我已经为你创建了自动化脚本，直接双击运行：
```
build-apk.bat
```

脚本会自动：
1. 检查 Java 环境
2. 检查 Android SDK
3. 构建前端
4. 同步到 Android 项目
5. 生成 APK

APK 位置：
```
pet-game-ui\android\app\build\outputs\apk\debug\app-debug.apk
```

---

### 方式 3: 使用 Android Studio（图形界面）

#### 步骤 1: 安装 Android Studio

1. 下载：https://developer.android.com/studio
2. 安装时选择：
   - Android SDK
   - Android Virtual Device（可选）

#### 步骤 2: 打开项目

```bash
cd c:\Users\Administrator\Desktop\demo\pet-game-ui
npx cap open android
```

这会用 Android Studio 打开项目。

#### 步骤 3: 等待 Gradle 同步

首次打开会下载依赖，可能需要几分钟。

#### 步骤 4: 构建 APK

在 Android Studio 中：
1. 点击菜单：Build → Build Bundle(s) / APK(s) → Build APK
2. 等待构建完成
3. 点击提示中的 "locate" 找到 APK 文件

APK 位置：
```
pet-game-ui\android\app\build\outputs\apk\debug\app-debug.apk
```

---

## 📤 安装 APK 到手机

### 方法 1: USB 传输

1. 用 USB 线连接手机和电脑
2. 将 APK 文件复制到手机
3. 在手机上点击 APK 文件安装
4. 允许"安装未知来源应用"

### 方法 2: 微信/QQ 发送

1. 通过微信或 QQ 将 APK 发送到手机
2. 在手机上点击下载的文件
3. 点击安装

### 方法 3: 网盘分享

1. 上传 APK 到百度网盘、阿里云盘等
2. 在手机端下载
3. 点击安装

---

## ⚙️ 首次运行配置

安装后首次打开应用：

1. 点击右上角 ⚙️ 设置按钮
2. 输入后端服务器地址：
   - 本地测试：`http://192.168.x.x:8093`（替换为你的电脑 IP）
   - 云端部署：`https://your-backend.railway.app`
3. 点击保存
4. 开始游戏！

---

## 🔧 常见问题

### Q1: GitHub Actions 构建失败怎么办？

检查：
1. 确保 `pet-game-ui` 目录存在
2. 确保 `package.json` 中有正确的构建脚本
3. 查看 Actions 日志中的错误信息

### Q2: 本地构建提示 "SDK not found"

解决：
1. 确保 Android SDK 已正确安装
2. 设置环境变量：
   ```bash
   set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk
   set PATH=%ANDROID_HOME%\platform-tools;%PATH%
   ```

### Q3: 构建的 APK 太大怎么办？

可以启用代码压缩：
编辑 `pet-game-ui/android/app/build.gradle`，在 `buildTypes` 中添加：
```gradle
release {
    minifyEnabled true
    shrinkResources true
}
```

然后构建 release 版本：
```bash
./gradlew assembleRelease
```

### Q4: 如何在真机上调试？

1. 在手机上开启"开发者选项"和"USB 调试"
2. 用 USB 连接电脑
3. 在 Android Studio 中点击 "Run"
4. 选择你的手机设备

---

## 💡 推荐方案

**对于个人使用**：

1. **首次构建**：使用 GitHub Actions（方式 1）
   - 无需配置环境
   - 云端自动完成
   - 5-10 分钟搞定

2. **后续更新**：
   - 修改代码后推送到 GitHub
   - Actions 自动构建新版本
   - 下载新 APK 发给朋友

**对于频繁开发**：

安装 Android Studio（方式 3），可以：
- 实时预览
- 快速调试
- 一键构建

---

## 📊 构建时间对比

| 方式 | 首次配置时间 | 每次构建时间 | 难度 |
|------|-------------|-------------|------|
| GitHub Actions | 5 分钟 | 5-10 分钟 | ⭐ |
| 命令行构建 | 30 分钟 | 3-5 分钟 | ⭐⭐⭐ |
| Android Studio | 1 小时 | 2-3 分钟 | ⭐⭐ |

---

## 🎯 下一步

构建完 APK 后：

1. ✅ 测试应用在手机上是否正常运行
2. ✅ 配置后端服务器地址
3. ✅ 分享给朋友使用
4. ✅ 根据需要发布到应用商店

祝你构建顺利！🚀
