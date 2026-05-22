# 宠物养成游戏 - Electron 桌面应用打包指南

## 📦 打包步骤

### 1. 安装依赖

```bash
npm install
```

### 2. 构建前端

```bash
cd pet-game-ui
npm run build
cd ..
```

### 3. 构建后端 JAR 包

```bash
cd demo
.\mvnw.cmd clean package -DskipTests
cd ..
```

### 4. 开发模式运行（测试）

```bash
npm run dev
```

这会以开发模式启动 Electron 应用，加载 Vite 开发服务器。

### 5. 打包为 Windows 应用

```bash
npm run build:win
```

打包完成后，安装包会在 `dist-electron` 目录中。

### 6. 其他平台打包

```bash
# macOS
npm run build:mac

# Linux
npm run build:linux
```

---

## 🎯 使用说明

### 开发环境

1. 启动前端开发服务器：
   ```bash
   cd pet-game-ui
   npm run dev
   ```

2. 在另一个终端启动 Electron：
   ```bash
   npm run dev
   ```

### 生产环境

直接运行打包好的 `.exe` 文件即可，应用会自动启动后端服务。

---

## ⚙️ 配置说明

### 后端端口配置

如果需要修改后端端口，编辑 `electron-app/main.js` 中的：
```javascript
ipcMain.handle('get-backend-url', () => {
  return 'http://localhost:8092'; // 修改这里
});
```

### 窗口大小配置

编辑 `electron-app/main.js` 中的：
```javascript
mainWindow = new BrowserWindow({
  width: 1200,  // 宽度
  height: 800,  // 高度
  minWidth: 800,
  minHeight: 600,
  ...
});
```

---

## 📝 注意事项

1. **Java 环境**：用户电脑需要安装 Java 17+ 才能运行后端服务
2. **MySQL 数据库**：需要确保 MySQL 服务正在运行
3. **首次启动**：第一次启动可能需要较长时间，因为要编译 Spring Boot 项目
4. **防火墙**：可能需要允许应用通过防火墙

---

## 🔧 故障排除

### 后端启动失败

检查 `demo` 目录下是否有正确的 Maven 配置和依赖。

### 前端无法连接后端

确保后端服务已完全启动（查看控制台输出 "Started DemoApplication"）。

### 打包失败

清理缓存后重试：
```bash
rm -rf node_modules
npm install
npm run build:win
```

---

## 📊 安装包大小

- **Windows NSIS 安装包**：约 150-200 MB
  - Electron 运行时：~100 MB
  - 前端资源：~5 MB
  - 后端 JAR：~20 MB
  - 其他依赖：~25 MB

---

## 🚀 优化建议

1. **减小体积**：可以使用 asar 打包压缩资源
2. **自动更新**：集成 electron-updater 实现自动更新
3. **原生菜单**：添加应用菜单和快捷键
4. **系统托盘**：最小化到系统托盘
5. **通知功能**：使用 Electron 通知 API
