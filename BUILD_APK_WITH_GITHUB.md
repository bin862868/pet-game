# ⚠️ 磁盘空间不足 - 使用 GitHub Actions 构建 APK

## 问题说明

当前 C 盘剩余空间不足以完成 Android APK 的本地构建。

**解决方案**：使用 GitHub Actions 在云端构建（免费，无需本地空间）

---

## 🚀 快速开始（5分钟）

### 步骤 1: 创建 GitHub 仓库

1. 访问 https://github.com/new
2. 创建一个新的公开或私有仓库
3. 记下仓库地址，例如：`https://github.com/你的用户名/pet-game.git`

### 步骤 2: 推送代码到 GitHub

在项目根目录运行：

```bash
cd c:\Users\Administrator\Desktop\demo

# 初始化 Git（如果还没有）
git init

# 添加所有文件
git add .

# 提交
git commit -m "Initial commit with Android support"

# 关联远程仓库（替换为你的仓库地址）
git remote add origin https://github.com/你的用户名/pet-game.git

# 推送到 GitHub
git push -u origin main
```

### 步骤 3: 自动构建 APK

1. 推送完成后，访问你的 GitHub 仓库
2. 点击 **"Actions"** 标签
3. 你会看到 "Build Android APK" 工作流正在运行
4. 等待 5-10 分钟

### 步骤 4: 下载 APK

构建完成后，有两种方式获取 APK：

**方式 A: 从 Artifacts 下载**
1. 在 Actions 页面点击最新的构建
2. 向下滚动找到 "Artifacts" 部分
3. 点击 `app-debug` 下载 APK

**方式 B: 从 Releases 下载**
1. 在仓库主页点击 "Releases"
2. 下载最新版本的 APK

---

## 💡 为什么选择 GitHub Actions？

| 对比项 | 本地构建 | GitHub Actions |
|--------|---------|----------------|
| 磁盘空间 | 需要 10GB+ | ✅ 不需要 |
| 配置时间 | 1-2 小时 | ✅ 5 分钟 |
| 构建速度 | 3-5 分钟 | 5-10 分钟 |
| 历史记录 | ❌ 手动管理 | ✅ 自动保存 |
| 成本 | 电费 + 时间 | ✅ 完全免费 |

---

## 🔄 后续更新

每次修改代码后：

```bash
git add .
git commit -m "更新说明"
git push
```

GitHub Actions 会自动构建新的 APK！

---

## ❓ 常见问题

### Q: GitHub Actions 是免费的吗？
A: 是的！GitHub 为每个账户提供每月 2000 分钟的免费构建时间，对于个人项目完全够用。

### Q: 构建失败怎么办？
A: 
1. 检查 Actions 页面的日志
2. 确保所有文件都已提交
3. 确认 `.github/workflows/build-apk.yml` 存在

### Q: 可以自定义构建配置吗？
A: 可以！编辑 `.github/workflows/build-apk.yml` 文件即可。

---

## 📱 获取 APK 后的步骤

1. 将 APK 文件发送到手机
2. 在手机上允许"安装未知来源应用"
3. 点击 APK 文件安装
4. 打开应用，配置服务器地址
5. 开始游戏！

---

## 🎯 立即开始

现在就执行以下步骤：

```bash
cd c:\Users\Administrator\Desktop\demo
git init
git add .
git commit -m "Initial commit"
git remote add origin https://github.com/你的用户名/仓库名.git
git push -u origin main
```

然后去 GitHub 查看 Actions 页面，等待 APK 构建完成！

祝你成功！🚀
