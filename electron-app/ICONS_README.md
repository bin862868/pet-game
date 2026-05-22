# 应用图标说明

## 📍 需要准备的图标文件

为了完成 Electron 打包，您需要准备以下图标文件并放入 `electron-app` 目录：

### Windows
- **icon.ico** - Windows 应用图标（256x256 或更大）

### macOS  
- **icon.icns** - macOS 应用图标

### Linux
- **icon.png** - Linux 应用图标（512x512 PNG）

## 🎨 如何制作图标

### 方法一：在线转换工具

1. 准备一张 PNG 图片（建议 1024x1024）
2. 访问 https://convertio.co/zh/png-ico/ 转换为 .ico
3. 访问 https://cloudconvert.com/png-to-icns 转换为 .icns

### 方法二：使用设计软件

- Photoshop、GIMP 等导出为不同格式

### 方法三：暂时跳过

如果暂时没有图标，可以：
1. 删除 `package.json` 中的 `"icon"` 配置
2. Electron 会使用默认图标
3. 后续再添加自定义图标

## 📦 推荐的图标尺寸

- **最小**: 256x256
- **推荐**: 512x512
- **最佳**: 1024x1024

确保图标清晰、简洁，在小尺寸下也能识别。
