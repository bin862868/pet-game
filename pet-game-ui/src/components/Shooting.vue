<template>
  <div class="shooting-container">
    <div class="game-header">
      <button @click="startGame" class="btn-new-game">🔄 新游戏</button>
      <button @click="$emit('exit')" class="btn-exit">🚪 退出</button>
      <div class="game-stats">
        <span class="score" :class="{ 'score-bump': scoreBump }">🎯 得分: {{ gameState?.score || 0 }}</span>
        <span class="time" :class="{ 'time-warning': timeLeft <= 10 }">⏱️ 时间: {{ timeLeft }}s</span>
        <span class="accuracy">📊 命中率: {{ accuracy }}%</span>
        <span v-if="combo > 1" class="combo">🔥 连击 x{{ combo }}</span>
        <div class="health-bar-container">
          <span class="health-icon">❤️</span>
          <div class="health-bar-outer">
            <div class="health-bar-inner" :style="{ width: healthPercentage + '%' }"></div>
          </div>
          <span class="health-text">{{ playerHealth }}/{{ maxHealth }}</span>
        </div>
      </div>
    </div>

    <div class="game-area" @click="handleShoot" ref="gameArea">
      <!-- 背景网格 -->
      <div class="grid-background"></div>
      
      <!-- 准星 -->
      <div class="crosshair" :style="{ left: crosshairX + '%', top: crosshairY + '%' }">
        <div class="crosshair-circle"></div>
        <div class="crosshair-line horizontal"></div>
        <div class="crosshair-line vertical"></div>
      </div>
      
      <!-- 敌人 -->
      <div 
        v-for="enemy in gameState?.enemies || []" 
        :key="enemy.id"
        class="enemy"
        :class="{ 'enemy-hit': hitEnemies.includes(enemy.id) }"
        :style="{
          left: enemy.x + '%',
          top: enemy.y + '%',
          width: enemy.size + '%',
          height: enemy.size + '%',
          fontSize: (enemy.size / 2) + 'vw'
        }"
      >
        <span class="enemy-emoji">👾</span>
        <div class="enemy-health">
          <div class="health-bar" :style="{ width: (enemy.health / enemy.maxHealth * 100) + '%' }"></div>
        </div>
      </div>

      <!-- 射击特效 -->
      <div 
        v-for="effect in shootEffects" 
        :key="effect.id"
        class="shoot-effect"
        :style="{ left: effect.x + '%', top: effect.y + '%' }"
      >
        💥
      </div>

      <!-- 得分浮动 -->
      <div 
        v-for="float in floatingScores" 
        :key="float.id"
        class="floating-score"
        :class="float.type"
        :style="{ left: float.x + '%', top: float.y + '%' }"
      >
        {{ float.text }}
      </div>

      <!-- 游戏结束提示 -->
      <div v-if="gameState?.gameOver" class="game-over">
        <h2>{{ gameOverTitle }}</h2>
        <p class="game-over-reason">{{ gameOverReason }}</p>
        <div class="final-stats">
          <p class="final-score">最终得分: <span class="highlight">{{ gameState.score }}</span></p>
          <p>命中: <span class="hit">{{ gameState.hits }}</span> | 未命中: <span class="miss">{{ gameState.misses }}</span></p>
          <p>最高连击: <span class="combo-highlight">{{ maxCombo }}</span></p>
          <p>剩余血量: <span :class="playerHealth > 0 ? 'hit' : 'miss'">{{ playerHealth }}</span></p>
          <p>受到伤害: <span class="miss">{{ damageTaken }}</span></p>
          <p class="reward">💰 获得金币: <span class="gold">{{ rewardCoins }}</span></p>
        </div>
        <button @click="startGame" class="btn-restart">🔄 再来一局</button>
      </div>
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
const crosshairX = ref(50)
const crosshairY = ref(50)
const gameArea = ref(null)
let updateInterval = null

// 新增状态
const combo = ref(0)           // 连击数
const maxCombo = ref(0)        // 最高连击
const hitEnemies = ref([])     // 被击中的敌人ID列表
const shootEffects = ref([])   // 射击特效
const floatingScores = ref([]) // 浮动得分
const scoreBump = ref(false)   // 得分动画
const effectIdCounter = ref(0) // 特效ID计数器

const timeLeft = computed(() => {
  return gameState.value?.timeLeft || 60
})

const playerHealth = computed(() => {
  return gameState.value?.playerHealth || 0
})

const maxHealth = computed(() => {
  return gameState.value?.maxHealth || 100
})

const damageTaken = computed(() => {
  return gameState.value?.damageTaken || 0
})

const healthPercentage = computed(() => {
  if (!gameState.value || !maxHealth.value) return 100
  return Math.max(0, (playerHealth.value / maxHealth.value) * 100)
})

const gameOverTitle = computed(() => {
  if (!gameState.value?.gameOver) return '游戏结束'
  return gameState.value.gameOverReason === 'player_dead' ? '💀 你被击败了！' : '🎉 时间到！'
})

const gameOverReason = computed(() => {
  if (!gameState.value?.gameOver) return ''
  return gameState.value.gameOverReason === 'player_dead' 
    ? '你的血量已耗尽，小怪太厉害了！' 
    : '60秒挑战结束，看看你的成绩吧！'
})

const accuracy = computed(() => {
  if (!gameState.value) return 0
  const hits = gameState.value.hits || 0
  const misses = gameState.value.misses || 0
  const total = hits + misses
  return total === 0 ? 0 : Math.round((hits / total) * 100)
})

const rewardCoins = computed(() => {
  if (!gameState.value || !gameState.value.gameOver) return 0
  return Math.floor((gameState.value.score || 0) / 10)
})

const startGame = async () => {
  // 重置状态
  combo.value = 0
  maxCombo.value = 0
  hitEnemies.value = []
  shootEffects.value = []
  floatingScores.value = []
  
  try {
    const res = await fetch(`${API_BASE}/api/pet/game/start`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ petId: props.petId, gameType: 'SHOOTING' })
    })
    const data = await res.json()
    if (data.code === 200) {
      gameState.value = data.data
      startUpdateLoop()
    }
  } catch (err) {
    console.error('开始游戏失败', err)
  }
}

const handleShoot = (event) => {
  if (!gameState.value || gameState.value.gameOver || !gameArea.value) return
  
  const rect = gameArea.value.getBoundingClientRect()
  const x = ((event.clientX - rect.left) / rect.width) * 100
  const y = ((event.clientY - rect.top) / rect.height) * 100
  
  // 添加射击特效
  addShootEffect(x, y)
  
  shoot(x, y)
}

const addShootEffect = (x, y) => {
  const id = effectIdCounter.value++
  shootEffects.value.push({ id, x, y })
  
  // 500ms后移除特效
  setTimeout(() => {
    shootEffects.value = shootEffects.value.filter(e => e.id !== id)
  }, 500)
}

const shoot = async (targetX, targetY) => {
  const previousScore = gameState.value?.score || 0
  
  try {
    const res = await fetch(`${API_BASE}/api/pet/game/move`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ petId: props.petId, gameType: 'SHOOTING', targetX: targetX, targetY: targetY })
    })
    
    const data = await res.json()
    if (data.code === 200) {
      const newScore = data.data.score || 0
      const scoreDiff = newScore - previousScore
      
      // 判断是否命中
      if (scoreDiff > 0) {
        // 命中：增加连击
        combo.value++
        if (combo.value > maxCombo.value) {
          maxCombo.value = combo.value
        }
        
        // 添加浮动得分（绿色）
        addFloatingScore(targetX, targetY, `+${scoreDiff}`, 'positive')
        
        // 得分动画
        scoreBump.value = true
        setTimeout(() => scoreBump.value = false, 300)
      } else if (scoreDiff < 0) {
        // 未命中：重置连击
        combo.value = 0
        
        // 添加浮动得分（红色）
        addFloatingScore(targetX, targetY, `${scoreDiff}`, 'negative')
      }
      
      gameState.value = res.data.data
      
      // 检查游戏是否结束
      if (gameState.value.gameOver) {
        stopUpdateLoop()
        emit('gameWon', res.data.data.currentCoins || 0)
      }
    }
  } catch (err) {
    console.error('射击失败', err)
  }
}

const addFloatingScore = (x, y, text, type) => {
  const id = effectIdCounter.value++
  floatingScores.value.push({ id, x, y, text, type })
  
  // 1秒后移除
  setTimeout(() => {
    floatingScores.value = floatingScores.value.filter(f => f.id !== id)
  }, 1000)
}

const startUpdateLoop = () => {
  // 每秒更新一次游戏状态（用于倒计时）
  updateInterval = setInterval(async () => {
    if (!gameState.value || gameState.value.gameOver) {
      stopUpdateLoop()
      return
    }
    
    try {
      const res = await fetch(`${API_BASE}/api/pet/game/move`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ petId: props.petId, gameType: 'SHOOTING' })
      })
      
      const data = await res.json()
      if (data.code === 200) {
        gameState.value = data.data
        
        if (gameState.value.gameOver) {
          stopUpdateLoop()
          emit('gameWon', data.data.currentCoins || 0)
        }
      }
    } catch (err) {
      console.error('更新游戏状态失败', err)
    }
  }, 1000)
}

const stopUpdateLoop = () => {
  if (updateInterval) {
    clearInterval(updateInterval)
    updateInterval = null
  }
}

// 鼠标移动更新准星位置
const handleMouseMove = (event) => {
  if (!gameArea.value) return
  const rect = gameArea.value.getBoundingClientRect()
  crosshairX.value = ((event.clientX - rect.left) / rect.width) * 100
  crosshairY.value = ((event.clientY - rect.top) / rect.height) * 100
}

onMounted(() => {
  startGame()
  window.addEventListener('mousemove', handleMouseMove)
})

onUnmounted(() => {
  stopUpdateLoop()
  window.removeEventListener('mousemove', handleMouseMove)
})
</script>

<style scoped>
.shooting-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  display: flex;
  flex-direction: column;
  z-index: 1000;
  overflow: hidden;
}

.game-header {
  padding: 15px;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(10px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 10;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.btn-new-game, .btn-exit, .btn-restart {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
  font-weight: bold;
}

.btn-new-game {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-exit {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.btn-restart {
  margin-top: 20px;
  padding: 15px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 18px;
}

.btn-new-game:hover, .btn-exit:hover, .btn-restart:hover {
  transform: scale(1.05) translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.4);
}

.game-stats {
  display: flex;
  gap: 20px;
  color: white;
  font-size: 18px;
  font-weight: bold;
  align-items: center;
}

.score, .time, .accuracy, .combo {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 20px;
  backdrop-filter: blur(5px);
  transition: all 0.3s;
}

.score-bump {
  animation: scoreBump 0.3s ease-out;
  background: rgba(255, 215, 0, 0.3);
}

@keyframes scoreBump {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

.time-warning {
  animation: timePulse 1s infinite;
  background: rgba(255, 0, 0, 0.3);
}

@keyframes timePulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.combo {
  background: linear-gradient(135deg, #ff6b6b, #ffa500);
  animation: comboGlow 0.5s infinite alternate;
}

@keyframes comboGlow {
  from { box-shadow: 0 0 10px rgba(255, 107, 107, 0.5); }
  to { box-shadow: 0 0 20px rgba(255, 165, 0, 0.8); }
}

.health-bar-container {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

.health-icon {
  font-size: 24px;
  animation: heartBeat 1s infinite;
}

@keyframes heartBeat {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.health-bar-outer {
  width: 150px;
  height: 20px;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 10px;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.health-bar-inner {
  height: 100%;
  background: linear-gradient(90deg, #ff6b6b, #ffa500, #00ff88);
  transition: width 0.3s ease-out;
  box-shadow: 0 0 10px rgba(0, 255, 136, 0.5);
}

.health-text {
  font-size: 16px;
  font-weight: bold;
  color: white;
  min-width: 60px;
}

.game-area {
  flex: 1;
  position: relative;
  cursor: crosshair;
  overflow: hidden;
}

.grid-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 50px 50px;
  pointer-events: none;
}

.crosshair {
  position: absolute;
  width: 50px;
  height: 50px;
  pointer-events: none;
  transform: translate(-50%, -50%);
  z-index: 100;
}

.crosshair-circle {
  position: absolute;
  width: 100%;
  height: 100%;
  border: 2px solid rgba(255, 0, 0, 0.8);
  border-radius: 50%;
  box-shadow: 0 0 10px rgba(255, 0, 0, 0.5);
}

.crosshair-line {
  position: absolute;
  background: rgba(255, 0, 0, 0.8);
}

.crosshair-line.horizontal {
  width: 100%;
  height: 2px;
  top: 50%;
  transform: translateY(-50%);
}

.crosshair-line.vertical {
  width: 2px;
  height: 100%;
  left: 50%;
  transform: translateX(-50%);
}

.enemy {
  position: absolute;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transform: translate(-50%, -50%);
  cursor: crosshair;
  user-select: none;
  transition: transform 0.1s;
}

.enemy:hover {
  transform: translate(-50%, -50%) scale(1.1);
}

.enemy-emoji {
  font-size: inherit;
  animation: enemyFloat 2s ease-in-out infinite;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.3));
}

@keyframes enemyFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.enemy-hit {
  animation: enemyHit 0.3s ease-out;
}

@keyframes enemyHit {
  0% { transform: translate(-50%, -50%) scale(1); filter: brightness(1); }
  50% { transform: translate(-50%, -50%) scale(1.3); filter: brightness(2); }
  100% { transform: translate(-50%, -50%) scale(0); opacity: 0; }
}

.enemy-health {
  width: 100%;
  height: 4px;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 2px;
  margin-top: 5px;
  overflow: hidden;
}

.health-bar {
  height: 100%;
  background: linear-gradient(90deg, #ff6b6b, #ffa500);
  transition: width 0.3s;
  box-shadow: 0 0 5px rgba(255, 107, 107, 0.5);
}

.shoot-effect {
  position: absolute;
  font-size: 40px;
  pointer-events: none;
  transform: translate(-50%, -50%);
  animation: effectExplode 0.5s ease-out forwards;
  z-index: 50;
}

@keyframes effectExplode {
  0% { transform: translate(-50%, -50%) scale(0); opacity: 1; }
  50% { transform: translate(-50%, -50%) scale(1.5); opacity: 0.8; }
  100% { transform: translate(-50%, -50%) scale(2); opacity: 0; }
}

.floating-score {
  position: absolute;
  font-size: 24px;
  font-weight: bold;
  pointer-events: none;
  transform: translate(-50%, -50%);
  animation: floatUp 1s ease-out forwards;
  z-index: 150;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
}

.floating-score.positive {
  color: #00ff88;
}

.floating-score.negative {
  color: #ff4757;
}

@keyframes floatUp {
  0% { transform: translate(-50%, -50%) translateY(0); opacity: 1; }
  100% { transform: translate(-50%, -50%) translateY(-50px); opacity: 0; }
}

.game-over {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(0, 0, 0, 0.95);
  padding: 50px;
  border-radius: 20px;
  text-align: center;
  color: white;
  z-index: 200;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.8);
  border: 2px solid rgba(255, 255, 255, 0.1);
}

.game-over h2 {
  font-size: 42px;
  margin-bottom: 15px;
  background: linear-gradient(135deg, #FFD700, #FFA500);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.game-over-reason {
  font-size: 18px;
  color: #ffa500;
  margin-bottom: 25px;
  font-style: italic;
}

.final-stats {
  font-size: 20px;
  line-height: 2;
}

.final-score {
  font-size: 28px;
  margin-bottom: 15px;
}

.highlight {
  color: #FFD700;
  font-weight: bold;
  font-size: 32px;
}

.hit {
  color: #00ff88;
  font-weight: bold;
}

.miss {
  color: #ff4757;
  font-weight: bold;
}

.combo-highlight {
  color: #ffa500;
  font-weight: bold;
  font-size: 24px;
}

.reward {
  margin-top: 20px;
  font-size: 24px;
}

.gold {
  color: #FFD700;
  font-weight: bold;
  font-size: 28px;
  text-shadow: 0 0 10px rgba(255, 215, 0, 0.5);
}
</style>
