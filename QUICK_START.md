# ⚡ 5分钟快速打包指南

## 🎯 目标

在 5 分钟内将 Web 应用打包为 Windows 桌面应用（.exe）

---

## 📋 前置条件

确保已安装：
- ✅ Node.js 16+ ([下载](https://nodejs.org/))
- ✅ Java 17+ 
- ✅ MySQL 8.0+

---

## 🚀 步骤

### 第1步：打开命令行

在项目根目录（`c:\Users\Administrator\Desktop\demo`）打开 CMD 或 PowerShell

### 第2步：运行打包脚本

```bash
build-app.bat
```

或者手动执行：

```bash
# 安装依赖
npm install

# 构建前端
cd pet-game-ui
npm run build
cd ..

# 构建后端
cd demo
.\mvnw.cmd clean package -DskipTests
cd ..

# 打包
npm run build:win
```

### 第3步：等待完成

整个过程大约需要 3-5 分钟（取决于网络速度和电脑性能）

### 第4步：找到安装包

打包完成后，在 `dist-electron` 目录中找到：
```
宠物养成游戏 Setup 1.0.0.exe
```

### 第5步：安装并运行

双击 `.exe` 文件安装，然后启动应用！

---

## ❓ 遇到问题？

### 问题1：npm install 失败

**解决方案**：
```bash
# 清理缓存
npm cache clean --force

# 使用淘宝镜像
npm config set registry https://registry.npmmirror.com

# 重新安装
npm install
```

### 问题2：前端构建失败

**解决方案**：
```bash
cd pet-game-ui
rm -rf node_modules
npm install
npm run build
```

### 问题3：后端构建失败

**解决方案**：
```bash
cd demo
.\mvnw.cmd clean
.\mvnw.cmd package -DskipTests
```

### 问题4：打包时提示找不到图标

**解决方案**：
暂时删除 `package.json` 中的图标配置：
```json
"win": {
  "target": [...],
  // "icon": "electron-app/icon.ico"  ← 注释掉这行
}
```

---

## 💡 小贴士

1. **首次打包较慢**：需要下载 Electron 运行时（约 100MB）
2. **查看进度**：控制台会显示详细的打包进度
3. **重试机制**：如果某步失败，修复后可以从该步骤重新开始
4. **磁盘空间**：确保至少有 2GB 可用空间

---

## ✅ 验证成功

打包成功后，您应该看到：

```
========================================
  ✅ 打包成功！
  安装包位置: dist-electron\
========================================
```

并且 `dist-electron` 目录中包含：
- `宠物养成游戏 Setup 1.0.0.exe` （安装包）
- `win-unpacked/` （免安装版本）

---

## 🎉 完成！

现在您可以：
1. 双击安装包进行安装
2. 或者直接运行 `win-unpacked` 中的可执行文件
3. 分享给朋友使用

祝您使用愉快！🎮
