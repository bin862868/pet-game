<template>
  <div class="app-container">
    <div class="header">
      <h1>🐾 宠物养成小程序</h1>
      <button @click="showSettings = true" class="btn-settings">⚙️</button>
    </div>
    
    <!-- 设置对话框 -->
    <div v-if="showSettings" class="modal-overlay" @click="showSettings = false">
      <div class="modal-content" @click.stop>
        <h2>服务器设置</h2>
        <input 
          v-model="serverUrl" 
          placeholder="输入后端服务器地址"
          class="input-url"
        />
        <div class="modal-buttons">
          <button @click="saveServerUrl" class="btn-save">保存</button>
          <button @click="showSettings = false" class="btn-cancel">取消</button>
        </div>
      </div>
    </div>
    
    <PetDisplay 
      ref="petDisplayRef"
      :pet="pet" 
      @interact="handleInteract"
    />
    
    <StatusBars :pet="pet" />
    
    <LevelDisplay :pet="pet" />
    
    <div class="coins-display">💰 金币: {{ pet?.coins || 0 }}</div>

    <div v-if="!showGame">
      <ControlPanel 
        @feed="handleFeed" 
        @drink="handleDrink"
      />
      <div class="game-buttons">
        <button @click="startGame('MINESWEEPER')" class="btn-game btn-minesweeper">💣 扫雷 (40金币)</button>
        <button @click="startGame('GOMOKU_AI')" class="btn-game btn-gomoku">🤖 AI五子棋 (50金币)</button>
        <button @click="startGame('SNAKE')" class="btn-game btn-snake">🐍 贪吃蛇 (30金币)</button>
        <button @click="startGame('SHOOTING')" class="btn-game btn-shooting">🔫 射击游戏 (60金币)</button>
      </div>
    </div>

    <Minesweeper 
      v-if="showGame && currentGame === 'MINESWEEPER'"
      :pet-id="petId" 
      @game-won="handleGameWon"
      @game-over="handleGameOver"
      @exit="closeGame"
    />

    <Gomoku 
      v-if="showGame && (currentGame === 'GOMOKU' || currentGame === 'GOMOKU_AI')"
      :pet-id="petId" 
      @game-won="handleGameWon"
      @exit="closeGame"
    />

    <Snake 
      v-if="showGame && currentGame === 'SNAKE'"
      :pet-id="petId" 
      @game-won="handleGameWon"
      @exit="closeGame"
    />

    <Shooting 
      v-if="showGame && currentGame === 'SHOOTING'"
      :pet-id="petId" 
      @game-won="handleGameWon"
      @exit="closeGame"
    />
    
    <div v-if="loading" class="loading">加载中...</div>
    <div v-if="error" class="error">{{ error }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import PetDisplay from './components/PetDisplay.vue'
import StatusBars from './components/StatusBars.vue'
import ControlPanel from './components/ControlPanel.vue'
import Minesweeper from './components/Minesweeper.vue'
import Gomoku from './components/Gomoku.vue'
import Snake from './components/Snake.vue'
import Shooting from './components/Shooting.vue'
import LevelDisplay from './components/LevelDisplay.vue'

const pet = ref(null)
const loading = ref(false)
const error = ref('')
const petId = ref(1)
const showGame = ref(false)
const currentGame = ref('')
const petDisplayRef = ref(null)
const showSettings = ref(false)

// 从 localStorage 读取 API 地址，默认为 localhost
const getApiBase = () => {
  const saved = localStorage.getItem('api_base_url')
  return saved || 'http://localhost:8093'
}

const serverUrl = ref(getApiBase())
const API_BASE = getApiBase()  // 不需要ref，直接使用字符串

// 保存 API 地址
const saveApiBase = (url) => {
  localStorage.setItem('api_base_url', url)
  API_BASE = url  // 直接赋值，不需要.value
}

// 保存服务器 URL
const saveServerUrl = () => {
  if (serverUrl.value) {
    saveApiBase(serverUrl.value)
    showSettings.value = false
    // 重新获取宠物数据
    fetchPet()
  }
}

const fetchPet = async (retryCount = 0) => {
  loading.value = true
  try {
    const res = await fetch(`${API_BASE}/api/pet/${petId.value}`)
    const data = await res.json()
    if (data.code === 200) {
      pet.value = data.data
      error.value = '' // 清除错误信息
    } else {
      // 如果宠物不存在，创建一个
      await createPet()
    }
  } catch (err) {
    console.error('获取宠物信息失败:', err)
    if (retryCount < 10) {
      // 最多重试10次，每次间隔1秒
      error.value = `正在连接服务器... (${retryCount + 1}/10)`
      setTimeout(() => fetchPet(retryCount + 1), 1000)
    } else {
      error.value = '无法连接到服务器，请确保应用已正确安装'
    }
  } finally {
    loading.value = false
  }
}

const createPet = async (retryCount = 0) => {
  try {
    const res = await fetch(`${API_BASE}/api/pet/create`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name: '小可爱' })
    })
    const data = await res.json()
    if (data.code === 200) {
      pet.value = data.data
      petId.value = data.data.id
      error.value = '' // 清除错误信息
    }
  } catch (err) {
    console.error('创建宠物失败:', err)
    if (retryCount < 10) {
      error.value = `正在连接服务器... (${retryCount + 1}/10)`
      setTimeout(() => createPet(retryCount + 1), 1000)
    } else {
      error.value = '无法连接到服务器，请确保应用已正确安装'
    }
  }
}

const handleFeed = async () => {
  try {
    const res = await fetch(`${API_BASE}/api/pet/${petId.value}/feed`, {
      method: 'POST'
    })
    const data = await res.json()
    if (data.code === 200) {
      pet.value = data.data
    } else {
      alert(data.message)
    }
  } catch (err) {
    error.value = '喂食失败'
  }
}

const handleDrink = async () => {
  try {
    const res = await fetch(`${API_BASE}/api/pet/${petId.value}/drink`, {
      method: 'POST'
    })
    const data = await res.json()
    if (data.code === 200) {
      pet.value = data.data
    } else {
      alert(data.message)
    }
  } catch (err) {
    error.value = '喂水失败'
  }
}

const handleInteract = async () => {
  try {
    const res = await fetch(`${API_BASE}/api/pet/${petId.value}/interact`, {
      method: 'POST'
    })
    const data = await res.json()
    if (data.code === 200) {
      pet.value = data.data
    }
  } catch (err) {
    error.value = '互动失败'
  }
}

const startGame = (gameType) => {
  currentGame.value = gameType
  showGame.value = true
}

const closeGame = () => {
  showGame.value = false
  currentGame.value = ''
}

const handleGameWon = (newCoins) => {
  if (pet.value) {
    pet.value.coins = newCoins
  }
  setTimeout(() => {
    closeGame()
  }, 2000)
}

const handleGameOver = () => {
  if (petDisplayRef.value) {
    petDisplayRef.value.triggerShake()
  }
}

onMounted(() => {
  fetchPet()
})
</script>

<style scoped>
.app-container {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
  padding: 2rem;
  border-radius: 20px;
  color: white;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.btn-settings {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 50%;
  transition: background 0.2s;
}

.btn-settings:hover {
  background: rgba(255,255,255,0.2);
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  padding: 30px;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.3);
  min-width: 300px;
  color: #333;
}

.modal-content h2 {
  margin-top: 0;
  color: #667eea;
}

.input-url {
  width: 100%;
  padding: 10px;
  margin: 15px 0;
  border: 2px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
}

.input-url:focus {
  outline: none;
  border-color: #667eea;
}

.modal-buttons {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 15px;
}

.btn-save, .btn-cancel {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  transition: transform 0.2s;
}

.btn-save {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-cancel {
  background: #f0f0f0;
  color: #333;
}

.btn-save:hover, .btn-cancel:hover {
  transform: scale(1.05);
}

h1 {
  margin-bottom: 2rem;
  font-size: 2rem;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
}

.loading, .error {
  text-align: center;
  margin-top: 1rem;
  font-size: 1.1rem;
}

.error {
  color: #ff6b6b;
}

.coins-display {
  font-size: 1.5rem;
  margin-bottom: 1rem;
  font-weight: bold;
  color: #ffd700;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.3);
}

.btn-game {
  margin-top: 1rem;
  padding: 10px 24px;
  border: none;
  border-radius: 20px;
  color: white;
  font-weight: bold;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  transition: transform 0.2s;
}

.game-buttons {
  display: flex;
  gap: 15px;
  justify-content: center;
  flex-wrap: wrap;
  margin-top: 1rem;
}

.btn-minesweeper {
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
}

.btn-gomoku {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.btn-snake {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.btn-shooting {
  background: linear-gradient(135deg, #ff416c 0%, #ff4b2b 100%);
}

.btn-game:hover {
  transform: scale(1.05);
}

.btn-back {
  margin-top: 1rem;
  padding: 8px 16px;
  background: rgba(255,255,255,0.2);
  border: 1px solid white;
  border-radius: 16px;
  color: white;
  cursor: pointer;
}
</style>
