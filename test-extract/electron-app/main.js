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
  
  const backendPath = path.join(__dirname, '..');
  console.log('后端路径:', backendPath);
  
  const command = process.platform === 'win32' 
    ? `cd "${backendPath}" && .\\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--server.port=${BACKEND_PORT}"`
    : `./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=${BACKEND_PORT}"`;
  
  console.log('执行命令:', command);
  
  backendProcess = spawn(command, {
    cwd: backendPath,
    shell: true,
    stdio: 'inherit'
  });

  backendProcess.on('error', (err) => {
    console.error('启动后端失败:', err);
  });

  backendProcess.on('close', (code) => {
    console.log(`后端服务已退出，代码: ${code}`);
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
    // 尝试更多可能的路径
    const possiblePaths = [
      path.join(__dirname, 'pet-game-ui', 'dist', 'index.html'),
      path.join(__dirname, '..', 'pet-game-ui', 'dist', 'index.html'),
      path.join(process.resourcesPath, 'app', 'pet-game-ui', 'dist', 'index.html'),
      path.join(process.resourcesPath, 'pet-game-ui', 'dist', 'index.html'),
      path.join(process.resourcesPath, 'app.asar.unpacked', 'pet-game-ui', 'dist', 'index.html')
    ];
    
    const fs = require('fs');
    let indexPath = null;
    
    for (const p of possiblePaths) {
      console.log('检查路径:', p);
      if (fs.existsSync(p)) {
        indexPath = p;
        console.log('✓ 找到前端文件:', indexPath);
        break;
      }
    }
    
    if (!indexPath) {
      console.error(' 前端文件未找到！尝试的路径:');
      possiblePaths.forEach(p => console.error('  -', p));
      // 显示更详细的错误信息
      const errorHtml = `
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="UTF-8">
          <style>
            body { font-family: Arial, sans-serif; padding: 20px; background: #f5f5f5; }
            h1 { color: #e74c3c; }
            .path { background: #fff; padding: 10px; margin: 5px 0; border-radius: 4px; font-family: monospace; }
          </style>
        </head>
        <body>
          <h1>前端文件未找到</h1>
          <p>请确保 pet-game-ui/dist 目录存在且已构建</p>
          <h3>尝试的路径：</h3>
          ${possiblePaths.map(p => `<div class="path">${p}</div>`).join('')}
        </body>
        </html>
      `;
      mainWindow.loadURL('data:text/html;charset=utf-8,' + encodeURIComponent(errorHtml));
      return;
    }
    
    mainWindow.loadFile(indexPath);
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
