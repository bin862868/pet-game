# 🎮 宠物养成游戏 - Electron 桌面应用

## ✨ 特性

- ✅ **跨平台支持**：Windows、macOS、Linux
- ✅ **一键启动**：自动启动后端服务
- ✅ **原生体验**：桌面应用窗口，支持最小化/最大化
- ✅ **离线运行**：无需浏览器，本地运行
- ✅ **完整功能**：包含所有 Web 版功能

---

## 🚀 快速开始

### 方式一：使用打包脚本（推荐）

双击运行 `build-app.bat`，会自动完成所有步骤。

### 方式二：手动打包

```bash
# 1. 安装依赖
npm install

# 2. 构建前端
cd pet-game-ui
npm run build
cd ..

# 3. 构建后端
cd demo
.\mvnw.cmd clean package -DskipTests
cd ..

# 4. 打包 Windows 应用
npm run build:win
```

---

## 📦 生成的文件

打包完成后，在 `dist-electron` 目录中会生成：

```
dist-electron/
├── 宠物养成游戏 Setup 1.0.0.exe    # Windows 安装包
└── win-unpacked/                    # 未打包的文件夹版本
```

---

## 💻 安装和使用

### Windows

1. 双击 `宠物养成游戏 Setup 1.0.0.exe`
2. 选择安装路径
3. 创建桌面快捷方式（可选）
4. 点击完成，应用会自动启动

### 首次启动

- 应用会自动启动 Spring Boot 后端服务
- 首次启动可能需要 10-30 秒
- 等待窗口出现即可使用

---

## 🔧 开发模式

如果您想修改代码并实时预览：

### 1. 启动前端开发服务器

```bash
cd pet-game-ui
npm run dev
```

### 2. 启动 Electron

在另一个终端：

```bash
npm run dev
```

这会以开发模式运行，支持热重载。

---

## ⚙️ 系统要求

### 最低配置

- **操作系统**：Windows 7+ / macOS 10.10+ / Linux Ubuntu 16.04+
- **内存**：4GB RAM
- **磁盘空间**：500MB 可用空间
- **Java**：JDK 17+（已内置或需单独安装）
- **数据库**：MySQL 8.0+（需预先安装并配置）

### 推荐配置

- **操作系统**：Windows 10/11
- **内存**：8GB RAM
- **磁盘空间**：1GB 可用空间

---

## 📊 应用架构

```
┌─────────────────────────────────┐
│       Electron 主进程           │
│  ┌───────────────────────────┐  │
│  │   BrowserWindow (渲染进程) │  │
│  │   ┌─────────────────────┐ │  │
│  │   │   Vue 3 前端界面     │ │  │
│  │   └─────────────────────┘ │  │
│  └───────────────────────────┘  │
│                                 │
│  ┌───────────────────────────┐  │
│  │   Spring Boot 后端服务     │  │
│  │   (自动启动和管理)         │  │
│  └───────────────────────────┘  │
└─────────────────────────────────┘
         ↓
    MySQL 数据库
```

---

## 🎯 功能列表

### 游戏模块

1. **🔫 射击游戏**
   - 第一人称视角
   - 血量系统
   - 连击机制
   - 60秒限时挑战

2. **🤖 AI 五子棋**
   - 智能 AI 对手
   - 棋型评分系统
   - 攻防结合策略

3. **💣 扫雷游戏**
   - 经典扫雷玩法
   - 旗帜标记
   - 一键通关

4. **🐍 贪吃蛇**
   - 经典贪吃蛇
   - 实时计分

### 宠物系统

- **升级系统**：喂食/喂水获得经验值
- **形象进化**：随等级长出四肢
- **尺寸增长**：每次升级变大
- **金币奖励**：通过游戏获得金币

---

## 🔍 常见问题

### Q1: 应用启动很慢？

A: 首次启动需要编译 Spring Boot 项目，这是正常的。后续启动会快很多。

### Q2: 提示无法连接后端？

A: 
1. 检查 Java 是否已安装（`java -version`）
2. 检查 MySQL 是否正在运行
3. 查看控制台输出的错误信息

### Q3: 如何卸载？

A: 
- Windows: 控制面板 → 程序和功能 → 卸载
- macOS: 拖拽到废纸篓
- Linux: 删除 AppImage 文件

### Q4: 可以自定义图标吗？

A: 可以！替换 `electron-app/icon.ico`（Windows）和 `icon.icns`（macOS）文件，然后重新打包。

---

## 🛠️ 高级配置

### 修改后端端口

编辑 `electron-app/main.js`：

```javascript
ipcMain.handle('get-backend-url', () => {
  return 'http://localhost:YOUR_PORT'; // 修改端口
});
```

### 修改窗口大小

编辑 `electron-app/main.js`：

```javascript
mainWindow = new BrowserWindow({
  width: 1400,  // 修改宽度
  height: 900,  // 修改高度
  ...
});
```

### 添加自动更新

安装 electron-updater：

```bash
npm install electron-updater
```

然后在 `main.js` 中配置更新服务器。

---

## 📝 许可证

MIT License

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

## 📧 联系方式

如有问题，请提交 GitHub Issue。
