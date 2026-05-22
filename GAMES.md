# 宠物养成小程序 - 游戏系统说明

## 🎮 已实现的游戏

### 1. 扫雷 (Minesweeper)
- **奖励**: 40 金币
- **玩法**: 经典16x16扫雷，40个地雷
- **特性**: 
  - 首次点击安全（不会踩到雷）
  - 自动展开空白区域
  - 右键标记旗子
- **操作**: 左键揭开格子，右键标记地雷

### 2. 五子棋 (Gomoku)
- **奖励**: 50 金币
- **玩法**: 15x15棋盘，黑白双方对弈
- **特性**:
  - 双人对战模式
  - 实时显示当前玩家
  - 自动判断胜负（五子连珠）
- **操作**: 点击棋盘落子

### 3. 贪吃蛇 (Snake)
- **奖励**: 30 金币
- **玩法**: 20x20网格，控制蛇吃食物
- **特性**:
  - 自动移动机制
  - 碰撞检测（墙壁和自身）
  - 实时分数统计
- **操作**: 使用方向按钮控制蛇的移动方向

## 🏗️ 系统架构

### 后端设计
```
Controller Layer (GameController)
    ↓
Service Layer (GameService Interface)
    ├── MinesweeperService
    ├── GomokuService
    └── SnakeService
    ↓
Repository Layer (PetRepository)
```

### 统一接口
所有游戏实现 `GameService` 接口：
- `startNewGame()`: 开始新游戏
- `makeMove(gameState, move)`: 执行游戏操作
- `getGameType()`: 获取游戏类型

### API 端点
- `POST /api/pet/game/start` - 开始指定类型的游戏
  ```json
  {
    "petId": 1,
    "gameType": "GOMOKU" // MINESWEEPER | GOMOKU | SNAKE
  }
  ```

- `POST /api/pet/game/move` - 执行游戏操作
  ```json
  {
    "petId": 1,
    "gameType": "SNAKE",
    "direction": "UP", // 仅贪吃蛇使用
    "row": 5,          // 五子棋/扫雷使用
    "col": 3           // 五子棋/扫雷使用
  }
  ```

## 💰 金币系统

| 游戏 | 胜利奖励 | 难度 |
|------|---------|------|
| 扫雷 | 40 金币 | ⭐⭐⭐ |
| 五子棋 | 50 金币 | ⭐⭐⭐⭐ |
| 贪吃蛇 | 30 金币 | ⭐⭐ |

## 🎨 前端组件

### 组件结构
```
src/components/
├── Minesweeper.vue  # 扫雷游戏
├── Gomoku.vue       # 五子棋游戏
├── Snake.vue        # 贪吃蛇游戏
├── PetDisplay.vue   # 宠物展示
├── StatusBars.vue   # 状态条
└── ControlPanel.vue # 控制面板
```

### 全屏游戏界面
所有游戏采用全屏设计（`position: fixed`），包含：
- 游戏标题栏（新游戏、退出按钮）
- 游戏状态显示
- 游戏主界面
- 胜利/失败提示

## 🚀 扩展新游戏

### 步骤 1: 创建游戏服务
```java
@Service
public class NewGameService implements GameService {
    @Override
    public Map<String, Object> startNewGame() {
        // 初始化游戏状态
    }
    
    @Override
    public Map<String, Object> makeMove(Map<String, Object> gameState, Map<String, Object> move) {
        // 处理游戏逻辑
    }
    
    @Override
    public String getGameType() {
        return "NEW_GAME";
    }
}
```

### 步骤 2: 在 GameType 枚举中添加
```java
public enum GameType {
    MINESWEEPER("扫雷", 40),
    GOMOKU("五子棋", 50),
    SNAKE("贪吃蛇", 30),
    NEW_GAME("新游戏", 60); // 添加新游戏
}
```

### 步骤 3: 在 GameController 中注册
```java
@Autowired
private NewGameService newGameService;

// 在 startGame 和 makeMove 方法中添加 case 分支
```

### 步骤 4: 创建前端组件
创建 `NewGame.vue`，实现游戏界面和交互逻辑。

### 步骤 5: 在 App.vue 中添加入口
```vue
<button @click="startGame('NEW_GAME')" class="btn-game">
  🎯 新游戏 (60金币)
</button>
```

## 📊 技术栈

### 后端
- Spring Boot 4.0.6
- Spring Data JPA
- MySQL 数据库
- Maven 构建工具

### 前端
- Vue 3 (Composition API)
- Vite 构建工具
- Axios HTTP 客户端
- CSS3 动画效果

## 🎯 未来扩展建议

1. **更多游戏**: 
   - 俄罗斯方块
   - 2048
   - 飞机大战

2. **功能增强**:
   - 游戏排行榜
   - 成就系统
   - 道具商店

3. **社交功能**:
   - 好友对战
   - 游戏分享
   - 评论系统

4. **优化改进**:
   - Redis 缓存游戏状态
   - WebSocket 实时对战
   - 移动端适配
