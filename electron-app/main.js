const { app, BrowserWindow, ipcMain } = require('electron');
const path = require('path');
const { spawn } = require('child_process');
const http = require('http');

let mainWindow;
let backendProcess;
const BACKEND_PORT = 8093;

// 启动 Spring Boot 后端服务
function startBackend() {
  console.log('正在启动后端服务...');
  
  // 优先使用打包后的文件，兼容开发环境
  const appPath = app.isPackaged 
    ? path.join(process.resourcesPath, 'app.asar.unpacked')
    : path.join(__dirname, '..');
  
  const jarPath = path.join(appPath, 'backend.jar');
  
  // 优先使用打包的 JRE，如果没有则使用系统 Java
  let javaPath = 'java';
  const bundledJre = path.join(appPath, 'jre', 'bin', 'java.exe');
  const fs = require('fs');
  
  console.log('应用路径:', appPath);
  console.log('JAR 路径:', jarPath);
  console.log('JRE 路径:', bundledJre);
  console.log('JAR 是否存在:', fs.existsSync(jarPath));
  console.log('JRE 是否存在:', fs.existsSync(bundledJre));
  
  if (fs.existsSync(bundledJre)) {
    javaPath = bundledJre;
    console.log('✅ 使用打包的 JRE');
  } else if (fs.existsSync('java')) {
    console.log('⚠️  未找到打包的 JRE，尝试使用系统 Java');
  } else {
    console.error('❌ 错误：未找到 Java 运行时！');
    return;
  }
  
  const command = `"${javaPath}" -jar "${jarPath}" --server.port=${BACKEND_PORT}`;
  
  console.log('执行命令:', command);
  
  backendProcess = spawn(command, {
    cwd: appPath,
    shell: true,
    stdio: ['pipe', 'pipe', 'pipe']  // 捕获输出以便调试
  });

  // 捕获标准输出
  backendProcess.stdout.on('data', (data) => {
    console.log(`[后端] ${data.toString().trim()}`);
  });

  // 捕获错误输出
  backendProcess.stderr.on('data', (data) => {
    console.error(`[后端错误] ${data.toString().trim()}`);
  });

  backendProcess.on('error', (err) => {
    console.error('❌ 启动后端失败:', err.message);
  });

  backendProcess.on('close', (code) => {
    console.log(`后端服务已退出，代码: ${code}`);
    if (code !== 0) {
      console.error('后端启动异常，请检查日志');
    }
  });
}

// 等待后端服务就绪
function waitForBackendReady(maxAttempts = 30) {
  return new Promise((resolve) => {
    let attempts = 0;
    const interval = setInterval(async () => {
      attempts++;
      try {
        await new Promise((res, rej) => {
          const req = http.get(`http://localhost:${BACKEND_PORT}/api/pet/1`, (response) => {
            res();
          });
          req.on('error', rej);
          req.setTimeout(1000, () => { req.destroy(); rej(new Error('timeout')); });
        });
        console.log('后端服务已就绪！');
        clearInterval(interval);
        resolve(true);
      } catch (err) {
        console.log(`等待后端启动... (${attempts}/${maxAttempts})`);
        if (attempts >= maxAttempts) {
          clearInterval(interval);
          console.error('后端服务启动超时！');
          resolve(false);
        }
      }
    }, 1000);
  });
}

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1200,
    height: 800,
    minWidth: 800,
    minHeight: 600,
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true,
      preload: path.join(__dirname, 'preload.js')
    },
    title: '宠物养成游戏'
  });

  const isDev = process.env.NODE_ENV === 'development';
  if (isDev) {
    mainWindow.loadURL('http://localhost:5173');
    mainWindow.webContents.openDevTools();
  } else {
    // 生产环境：使用 resourcesPath 来定位 unpacked 的前端文件
    const indexPath = path.join(process.resourcesPath, 'app.asar.unpacked', 'pet-game-ui', 'dist', 'index.html');
    console.log('========== 生产模式 ==========');
    console.log('process.resourcesPath:', process.resourcesPath);
    console.log('加载前端文件:', indexPath);
    
    // 检查文件是否存在
    const fs = require('fs');
    if (!fs.existsSync(indexPath)) {
      console.error('❌ 前端文件不存在:', indexPath);
      console.log('尝试列出目录内容...');
      try {
        const dirPath = path.join(process.resourcesPath, 'app.asar.unpacked', 'pet-game-ui', 'dist');
        const files = fs.readdirSync(dirPath);
        console.log('目录内容:', files);
      } catch (e) {
        console.error('无法读取目录:', e.message);
      }
    } else {
      console.log('✅ 前端文件存在');
      const stats = fs.statSync(indexPath);
      console.log('文件大小:', stats.size, 'bytes');
    }
    
    // 监听加载事件
    mainWindow.webContents.on('did-fail-load', (event, errorCode, errorDescription) => {
      console.error('❌ 页面加载失败:', errorCode, errorDescription);
    });
    
    mainWindow.webContents.on('did-finish-load', () => {
      console.log('✅ 页面加载成功');
    });
    
    mainWindow.loadFile(indexPath);
    // 在生产环境也打开开发者工具以便调试
    mainWindow.webContents.openDevTools();
  }

  mainWindow.on('closed', () => {
    mainWindow = null;
  });
}

// 应用准备就绪
app.whenReady().then(async () => {
  startBackend();
  
  const ready = await waitForBackendReady(30);
  
  if (ready) {
    createWindow();
  } else {
    createWindow();
  }

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) {
      createWindow();
    }
  });
});

// 所有窗口关闭时
app.on('window-all-closed', () => {
  if (backendProcess) {
    backendProcess.kill();
    console.log('后端服务已停止');
  }
  
  if (process.platform !== 'darwin') {
    app.quit();
  }
});

// 应用退出前清理
app.on('before-quit', () => {
  if (backendProcess) {
    backendProcess.kill();
  }
});

// IPC 通信处理
ipcMain.handle('get-backend-url', () => {
  return `http://localhost:${BACKEND_PORT}`;
});
