# 📁 项目文件说明

## 🗂️ 目录结构

```
demo/
├── electron-app/              # Electron 应用文件
│   ├── main.js               # Electron 主进程（核心）
│   ├── preload.js            # 预加载脚本
│   ├── icon.ico              # Windows 图标（需添加）
│   ├── icon.icns             # macOS 图标（需添加）
│   ├── icon.png              # Linux 图标（需添加）
│   └── ICONS_README.md       # 图标制作说明
│
├── pet-game-ui/              # Vue 前端项目
│   ├── src/                  # 源代码
│   ├── dist/                 # 构建输出（打包时生成）
│   └── vite.config.js        # Vite 配置
│
├── demo/                     # Spring Boot 后端项目
│   ├── src/                  # Java 源代码
│   ├── target/               # JAR 包输出（打包时生成）
│   └── pom.xml               # Maven 配置
│
├── package.json              # Electron 项目配置 ⭐
├── build-app.bat             # 一键打包脚本 ⭐
├── start-dev.bat             # 开发模式启动脚本
├── .gitignore                # Git 忽略配置
│
├── QUICK_START.md            # ⚡ 5分钟快速开始指南
├── DESKTOP_APP_GUIDE.md      # 📖 完整使用文档
├── ELECTRON_README.md        # 🔧 技术文档
└── README_ELECTRON.md        # 本文件
```

---

## 🎯 核心文件说明

### 1. `package.json` - 项目配置

**作用**：定义依赖、脚本和打包配置

**关键配置**：
```json
{
  "scripts": {
    "start": "electron .",           // 启动应用
    "dev": "cross-env NODE_ENV=development electron .",  // 开发模式
    "build:win": "electron-builder --win"  // 打包 Windows
  },
  "build": {
    "productName": "宠物养成游戏",    // 应用名称
    "appId": "com.petgame.desktop"   // 应用 ID
  }
}
```

### 2. `electron-app/main.js` - 主进程

**作用**：
- 创建应用窗口
- 自动启动 Spring Boot 后端
- 管理应用生命周期
- 处理 IPC 通信

**关键功能**：
```javascript
// 启动后端服务
function startBackend() { ... }

// 创建窗口
function createWindow() { ... }

// 应用退出时清理
app.on('before-quit', () => { ... })
```

### 3. `electron-app/preload.js` - 预加载脚本

**作用**：在渲染进程和主进程之间建立安全的通信桥梁

### 4. `build-app.bat` - 一键打包脚本

**作用**：自动化完成所有打包步骤

**执行流程**：
1. 检查 Node.js
2. 安装依赖
3. 构建前端
4. 构建后端
5. 打包为 .exe

---

## 📦 打包产物

### 开发模式
```
无需打包，直接运行 npm run dev
```

### 生产模式
```
dist-electron/
├── 宠物养成游戏 Setup 1.0.0.exe    # 安装包（推荐）
└── win-unpacked/                    # 免安装版本
    ├── 宠物养成游戏.exe
    ├── resources/
    └── ...
```

---

## 🔧 配置文件说明

### 需要修改的配置

#### 1. 后端端口
**文件**：`electron-app/main.js`
```javascript
ipcMain.handle('get-backend-url', () => {
  return 'http://localhost:8092'; // 修改这里
});
```

#### 2. 窗口大小
**文件**：`electron-app/main.js`
```javascript
mainWindow = new BrowserWindow({
  width: 1200,  // 修改宽度
  height: 800,  // 修改高度
  ...
});
```

#### 3. 应用信息
**文件**：`package.json`
```json
{
  "name": "pet-game-desktop",      // 应用名称
  "version": "1.0.0",              // 版本号
  "author": "Your Name",           // 作者
  "build": {
    "productName": "宠物养成游戏"   // 显示名称
  }
}
```

---

## 🚀 常用命令

### 开发
```bash
npm run dev          # 开发模式启动
npm start            # 生产模式启动
```

### 打包
```bash
npm run build:win    # Windows
npm run build:mac    # macOS
npm run build:linux  # Linux
npm run build        # 所有平台
```

### 构建
```bash
cd pet-game-ui && npm run build     # 构建前端
cd demo && .\mvnw.cmd package       # 构建后端
```

---

## 📝 工作流程

### 开发流程
```
1. 修改代码
   ↓
2. 前端自动热重载（Vite）
   ↓
3. 重启 Electron 查看效果
   ↓
4. 重复 1-3
```

### 发布流程
```
1. 完成开发和测试
   ↓
2. 运行 build-app.bat
   ↓
3. 测试生成的 .exe
   ↓
4. 发布安装包
```

---

## ⚠️ 注意事项

### 1. 依赖管理
- 不要手动删除 `node_modules`，除非遇到问题
- 使用 `npm install` 安装依赖

### 2. 端口冲突
- 确保后端使用的端口（8092）未被占用
- 如有冲突，修改 `main.js` 中的端口配置

### 3. 数据库连接
- 用户电脑需要安装 MySQL
- 或者考虑使用嵌入式数据库（如 H2）

### 4. Java 环境
- 目标用户需要安装 Java 17+
- 或者将 JRE 打包到应用中（增加体积）

---

## 🎨 自定义选项

### 更换图标
1. 准备图标文件（见 `ICONS_README.md`）
2. 放入 `electron-app/` 目录
3. 重新打包

### 修改应用名称
编辑 `package.json`：
```json
{
  "build": {
    "productName": "新名称"
  }
}
```

### 添加系统托盘
在 `main.js` 中添加：
```javascript
const { Tray, Menu } = require('electron');
let tray = new Tray('icon.png');
tray.setContextMenu(Menu.buildFromTemplate([...])));
```

---

## 📊 性能优化建议

### 减小安装包体积
1. 使用 asar 压缩：
   ```json
   "build": {
     "asar": true
   }
   ```

2. 排除不必要的文件：
   ```json
   "files": [
     "!**/*.map",
     "!**/test/**"
   ]
   ```

### 提升启动速度
1. 预编译后端为 JAR 包
2. 使用快照启动
3. 延迟加载非关键资源

---

## 🆘 获取帮助

### 文档
- `QUICK_START.md` - 快速开始
- `DESKTOP_APP_GUIDE.md` - 完整指南
- `ELECTRON_README.md` - 技术细节

### 官方文档
- [Electron](https://www.electronjs.org/docs)
- [electron-builder](https://www.electron.build/)

### 社区
- GitHub Issues
- Stack Overflow
- Electron Discord

---

## ✅ 检查清单

打包前确认：
- [ ] 前端代码已构建（`npm run build`）
- [ ] 后端 JAR 包已生成
- [ ] 图标文件已准备好（可选）
- [ ] `package.json` 配置正确
- [ ] 有足够的磁盘空间（2GB+）

打包后确认：
- [ ] `.exe` 文件可以正常运行
- [ ] 后端服务自动启动
- [ ] 所有游戏功能正常
- [ ] 数据库连接正常
- [ ] 应用可以正常退出

---

## 🎉 恭喜！

您已经了解了所有必要的文件和工作流程。

现在可以：
1. 阅读 `QUICK_START.md` 开始打包
2. 或者直接运行 `build-app.bat`

祝您打包顺利！🚀
