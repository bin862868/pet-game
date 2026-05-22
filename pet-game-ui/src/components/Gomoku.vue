<template>
  <div class="gomoku-container">
    <div class="game-header">
      <button @click="startGame" class="btn-new-game">新游戏</button>
      <button @click="$emit('exit')" class="btn-exit">🚪 退出</button>
      <span v-if="gameState?.gameOver && gameState?.winner" class="win-msg">
        🎉 {{ gameState.winner === 1 ? '玩家' : 'AI' }}获胜！获得 50 金币
      </span>
    </div>

    <div class="board-info">
      <span>当前回合: {{ gameState?.currentPlayer === 1 ? '⚫ 你的回合' : '⚪ AI思考中...' }}</span>
      <span>步数: {{ gameState?.moveCount || 0 }}</span>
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
          :class="{ 'black': cell === 1, 'white': cell === 2 }"
          @click="handleClick(r, c)"
        >
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const API_BASE = 'http://localhost:8093';

const props = defineProps({
  petId: Number
})

const emit = defineEmits(['exit', 'gameWon'])

const gameState = ref(null)

const startGame = async () => {
  try {
    const res = await fetch(`${API_BASE}/api/pet/game/start`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ petId: props.petId, gameType: 'GOMOKU_AI' })
    })
    const data = await res.json()
    if (data.code === 200) {
      gameState.value = data.data
    }
  } catch (err) {
    console.error('开始游戏失败', err)
  }
}

const handleClick = async (r, c) => {
  if (!gameState.value || gameState.value.gameOver) return
  
  try {
    const res = await fetch(`${API_BASE}/api/pet/game/move`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ petId: props.petId, gameType: 'GOMOKU_AI', row: r, col: c })
    })
    
    const data = await res.json()
    if (data.code === 200) {
      gameState.value = data.data
      
      if (gameState.value.won) {
        emit('gameWon', data.data.currentCoins)
      }
    }
  } catch (err) {
    console.error('落子失败', err)
  }
}

onMounted(() => {
  startGame()
})
</script>

<style scoped>
.gomoku-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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

.board-info {
  margin-bottom: 15px;
  color: white;
  font-size: 18px;
  display: flex;
  gap: 30px;
}

.win-msg {
  color: #FFD700;
  font-size: 20px;
  font-weight: bold;
  animation: pulse 1s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.board {
  background: #DEB887;
  padding: 10px;
  border-radius: 8px;
  box-shadow: 0 8px 16px rgba(0,0,0,0.3);
}

.board-row {
  display: flex;
}

.cell {
  width: 30px;
  height: 30px;
  border: 1px solid #8B4513;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.cell:hover {
  background: rgba(255, 255, 255, 0.3);
}

.cell.black::before {
  content: '';
  width: 24px;
  height: 24px;
  background: radial-gradient(circle at 30% 30%, #666, #000);
  border-radius: 50%;
  box-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.cell.white::before {
  content: '';
  width: 24px;
  height: 24px;
  background: radial-gradient(circle at 30% 30%, #fff, #ddd);
  border-radius: 50%;
  box-shadow: 2px 2px 4px rgba(0,0,0,0.3);
  border: 1px solid #999;
}
</style>
