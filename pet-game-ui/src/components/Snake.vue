<template>
  <div class="snake-container">
    <div class="game-header">
      <button @click="startGame" class="btn-new-game">新游戏</button>
      <button @click="$emit('exit')" class="btn-exit">🚪 退出</button>
      <span v-if="gameState?.gameOver" class="game-over-msg">
        💥 游戏结束！得分: {{ gameState.score }}
      </span>
    </div>

    <div class="score-board">
      <span>得分: {{ gameState?.score || 0 }}</span>
    </div>
    
    <div class="controls-hint">
      <span> 使用 WASD 或方向键控制</span>
    </div>

    <div class="grid" v-if="gameState" :style="gridStyle">
      <div 
        v-for="(cell, index) in gridCells" 
        :key="index"
        class="cell"
        :class="getCellClass(cell.row, cell.col)"
      >
      </div>
    </div>

    <div class="controls">
      <button @click="changeDirection('UP')" class="control-btn">⬆️</button>
      <div class="horizontal-controls">
        <button @click="changeDirection('LEFT')" class="control-btn">⬅️</button>
        <button @click="changeDirection('RIGHT')" class="control-btn">➡️</button>
      </div>
      <button @click="changeDirection('DOWN')" class="control-btn">⬇️</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const API_BASE = 'http://localhost:8093';

const props = defineProps({
  petId: Number
})

const emit = defineEmits(['exit', 'gameWon'])

const gameState = ref(null)
let gameInterval = null
let pendingDirection = null  // 待发送的方向
const lastDirectionChange = ref(0)  // 上次方向改变时间

const gridSize = 20
const cellSize = 25

const gridStyle = computed(() => ({
  width: `${gridSize * cellSize}px`,
  height: `${gridSize * cellSize}px`,
  gridTemplateColumns: `repeat(${gridSize}, ${cellSize}px)`,
  gridTemplateRows: `repeat(${gridSize}, ${cellSize}px)`
}))

const gridCells = computed(() => {
  const cells = []
  for (let r = 0; r < gridSize; r++) {
    for (let c = 0; c < gridSize; c++) {
      cells.push({ row: r, col: c })
    }
  }
  return cells
})

const getCellClass = (row, col) => {
  if (!gameState.value) return ''
  
  const snake = gameState.value.snake || []
  const food = gameState.value.food
  
  if (food && row === food[0] && col === food[1]) {
    return 'food'
  }
  
  for (let i = 0; i < snake.length; i++) {
    if (row === snake[i][0] && col === snake[i][1]) {
      return i === 0 ? 'snake-head' : 'snake-body'
    }
  }
  
  return 'empty'
}

const startGame = async () => {
  try {
    const res = await fetch(`${API_BASE}/api/pet/game/start`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ petId: props.petId, gameType: 'SNAKE' })
    })
    const data = await res.json()
    if (data.code === 200) {
      gameState.value = data.data
      startAutoMove()
    }
  } catch (err) {
    console.error('开始游戏失败', err)
  }
}

const changeDirection = async (direction) => {
  if (!gameState.value || gameState.value.gameOver) return
  
  // 立即更新本地方向，提高响应速度
  const currentDir = gameState.value.direction
  if (
    (direction === 'UP' && currentDir !== 'DOWN') ||
    (direction === 'DOWN' && currentDir !== 'UP') ||
    (direction === 'LEFT' && currentDir !== 'RIGHT') ||
    (direction === 'RIGHT' && currentDir !== 'LEFT')
  ) {
    // 本地立即更新方向
    gameState.value.direction = direction
    pendingDirection = direction
    lastDirectionChange.value = Date.now()
  }
  
  // 异步发送到后端（不阻塞UI）
  try {
    fetch(`${API_BASE}/api/pet/game/move`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ petId: props.petId, gameType: 'SNAKE', direction: direction })
    }).then(res => res.json()).then(data => {
      if (data.code === 200) {
        gameState.value = data.data
        
        if (gameState.value.gameOver) {
          stopAutoMove()
        }
      }
    }).catch(err => {
      console.error('移动失败', err)
    })
  } catch (err) {
    console.error('发送请求失败', err)
  }
}

const startAutoMove = () => {
  stopAutoMove()
  gameInterval = setInterval(() => {
    if (gameState.value && !gameState.value.gameOver) {
      changeDirection(gameState.value.direction)
    }
  }, 300)
}

const stopAutoMove = () => {
  if (gameInterval) {
    clearInterval(gameInterval)
    gameInterval = null
  }
}

// WASD 键盘控制
const handleKeyDown = (event) => {
  if (!gameState.value || gameState.value.gameOver) return
  
  let direction = null
  switch(event.key.toLowerCase()) {
    case 'w':
    case 'arrowup':
      direction = 'UP'
      break
    case 's':
    case 'arrowdown':
      direction = 'DOWN'
      break
    case 'a':
    case 'arrowleft':
      direction = 'LEFT'
      break
    case 'd':
    case 'arrowright':
      direction = 'RIGHT'
      break
  }
  
  if (direction) {
    event.preventDefault()
    changeDirection(direction)
  }
}

onMounted(() => {
  startGame()
  window.addEventListener('keydown', handleKeyDown)
})

onUnmounted(() => {
  stopAutoMove()
  window.removeEventListener('keydown', handleKeyDown)
})
</script>

<style scoped>
.snake-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.game-header {
  margin-bottom: 20px;
  display: flex;
  gap: 15px;
  align-items: center;
}

.btn-new-game, .btn-exit {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  transition: transform 0.2s;
}

.btn-new-game {
  background: #4CAF50;
  color: white;
}

.btn-exit {
  background: #f44336;
  color: white;
}

.btn-new-game:hover, .btn-exit:hover {
  transform: scale(1.05);
}

.game-over-msg {
  color: #FFD700;
  font-size: 20px;
  font-weight: bold;
}

.score-board {
  margin-bottom: 15px;
  color: white;
  font-size: 24px;
  font-weight: bold;
}

.controls-hint {
  margin-bottom: 10px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 16px;
  background: rgba(0, 0, 0, 0.3);
  padding: 8px 16px;
  border-radius: 8px;
}

.grid {
  display: grid;
  background: #1a1a2e;
  border: 3px solid #16213e;
  border-radius: 8px;
  overflow: hidden;
}

.cell {
  width: 25px;
  height: 25px;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.cell.empty {
  background: #1a1a2e;
}

.cell.snake-head {
  background: linear-gradient(135deg, #00ff88, #00cc6a);
  border-radius: 4px;
  box-shadow: 0 0 10px rgba(0, 255, 136, 0.5);
}

.cell.snake-body {
  background: linear-gradient(135deg, #00d4ff, #0099cc);
  border-radius: 3px;
}

.cell.food {
  background: radial-gradient(circle, #ff6b6b, #ee5a6f);
  border-radius: 50%;
  animation: pulse 0.5s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

.controls {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.horizontal-controls {
  display: flex;
  gap: 10px;
}

.control-btn {
  width: 60px;
  height: 60px;
  font-size: 24px;
  border: none;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  cursor: pointer;
  transition: all 0.2s;
}

.control-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.1);
}

.control-btn:active {
  transform: scale(0.95);
}
</style>
