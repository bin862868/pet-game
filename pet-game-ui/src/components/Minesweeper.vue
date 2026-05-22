<template>
  <div class="minesweeper-container">
    <div class="game-header">
      <button @click="startGame" class="btn-new-game">新游戏</button>
      <button @click="instantWin" class="btn-instant-win">✨ 一键通关</button>
      <button @click="$emit('exit')" class="btn-exit">🚪 退出</button>
      <span v-if="gameState?.won" class="win-msg">🎉 恭喜获胜！获得 40 金币</span>
      <span v-if="gameState?.gameOver && !gameState?.won" class="lose-msg">💥 踩到雷了！</span>
    </div>

    <div class="board" v-if="gameState">
      <div 
        v-for="(row, r) in gameState.board" 
        :key="r" 
        class="board-row"
      >
        <div 
          v-for="(cell, c) in row" 
          :key="c"
          class="cell"
          :class="{
            'revealed': gameState.revealed[r][c],
            'mine': cell === 'M' && gameState.revealed[r][c],
            'flagged': gameState.flagged[r][c]
          }"
          @click="handleClick(r, c)"
          @contextmenu.prevent="handleRightClick(r, c)"
        >
          <span v-if="gameState.revealed[r][c]">
            <span v-if="cell === 'M'" class="mine-icon">💣</span>
            <span v-else-if="cell !== '0'">{{ cell }}</span>
          </span>
          <span v-else-if="gameState.flagged[r][c]" class="flag-icon">🚩</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const API_BASE = 'http://localhost:8093';

const props = defineProps({
  petId: Number
})

const emit = defineEmits(['gameWon', 'gameOver'])

const gameState = ref(null)

const startGame = async () => {
  try {
    const res = await fetch(`${API_BASE}/api/pet/minesweeper/start`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ petId: props.petId })
    })
    const data = await res.json()
    if (data.code === 200) {
      gameState.value = data.data
    } else {
      console.error('启动游戏失败:', data.message)
    }
  } catch (err) {
    console.error('启动扫雷失败', err)
    alert('无法连接到后端，请检查后端服务是否启动')
  }
}

const handleClick = async (r, c) => {
  // 如果游戏已结束、格子已揭开或已插旗，则不执行任何操作
  if (!gameState.value || gameState.value.gameOver || gameState.value.revealed[r][c] || gameState.value.flagged[r][c]) return
  
  try {
    const res = await fetch(`${API_BASE}/api/pet/minesweeper/reveal`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ petId: props.petId, row: r, col: c })
    })
    const data = await res.json()
    if (data.code === 200) {
      // 保留前端的旗子状态
      const oldFlagged = gameState.value.flagged
      gameState.value = data.data
      // 恢复旗子状态
      if (oldFlagged) {
        for (let i = 0; i < 16; i++) {
          for (let j = 0; j < 16; j++) {
            if (oldFlagged[i][j]) {
              gameState.value.flagged[i][j] = true
            }
          }
        }
      }
      if (gameState.value.won) {
        emit('gameWon', data.currentCoins)
      }
      if (gameState.value.gameOver && !gameState.value.won) {
        emit('gameOver')
      }
    }
  } catch (err) {
    console.error('揭开格子失败', err)
  }
}

const handleRightClick = (r, c) => {
  if (!gameState.value || gameState.value.gameOver || gameState.value.revealed[r][c]) return
  gameState.value.flagged[r][c] = !gameState.value.flagged[r][c]
}

const instantWin = async () => {
  console.log('点击一键通关, 当前状态:', gameState.value)
  if (!gameState.value) {
    alert('游戏尚未开始，请稍后再试')
    return
  }
  if (gameState.value.gameOver) {
    alert('本局游戏已结束，请点击“新游戏”重新开始')
    return
  }
  
  try {
    // 调用后端一键通关接口
    const res = await axios.post('/api/pet/minesweeper/reveal', {
      petId: props.petId,
      row: -1, // 特殊标记，代表一键通关
      col: -1
    })
    
    if (res.data.code === 200) {
      // 更新前端游戏状态为胜利
      gameState.value.won = true
      gameState.value.gameOver = true
      
      // 揭开所有格子以显示胜利画面
      for (let i = 0; i < 16; i++) {
        for (let j = 0; j < 16; j++) {
          gameState.value.revealed[i][j] = true
        }
      }

      // 通知父组件更新金币（使用后端返回的最新金币数）
      if (res.data.currentCoins !== undefined) {
        emit('gameWon', res.data.currentCoins)
      }
    } else {
      console.error('一键通关失败:', res.data.message)
    }
  } catch (err) {
    console.error('一键通关请求出错', err)
  }
}

// 初始化时自动开始一局
startGame()
</script>

<style scoped>
.minesweeper-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.85);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  overflow: auto;
}

.game-header {
  margin-bottom: 1rem;
  display: flex;
  gap: 1rem;
  align-items: center;
}

.btn-new-game {
  padding: 8px 16px;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-exit {
  padding: 8px 16px;
  background: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-left: 8px;
}

.btn-instant-win {
  padding: 8px 16px;
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-left: 8px;
  font-weight: bold;
}

.win-msg { color: #ffd700; font-weight: bold; }
.lose-msg { color: #ff6b6b; font-weight: bold; }

.board {
  display: inline-block;
  background: #bdbdbd;
  padding: 4px;
  border-radius: 4px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.3);
}

.board-row {
  display: flex;
}

.cell {
  width: 24px;
  height: 24px;
  border: 1px solid #7b7b7b;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  background: #c0c0c0;
  user-select: none;
}

.cell.revealed {
  background: #e0e0e0;
  border: 1px solid #bdbdbd;
}

.cell.mine {
  background: #ff6b6b;
}

.mine-icon { font-size: 16px; }
.flag-icon { font-size: 14px; }

/* 数字颜色 */
.cell.revealed span:nth-child(1) { color: blue; } /* 1 */
</style>
