<template>
  <div class="pet-container">
    <div 
      class="pet-image" 
      :class="{ 'bounce': isAnimating, 'shake': isShaking, 'walk': isWalking }"
      :style="{ fontSize: petSize + 'rem' }"
      @click="handleInteract"
    >
      <div class="pet-body">
        {{ petEmoji }}
      </div>
      <div v-if="showLevel >= 3" class="pet-limb left-arm">🦾</div>
      <div v-if="showLevel >= 3" class="pet-limb right-arm">🦾</div>
      <div v-if="showLevel >= 5" class="pet-limb left-leg">🦿</div>
      <div v-if="showLevel >= 5" class="pet-limb right-leg">🦿</div>
      <div v-if="showBubble" class="speech-bubble">
        {{ bubbleText }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const props = defineProps({
  pet: Object
})

const emit = defineEmits(['interact'])

const isAnimating = ref(false)
const isShaking = ref(false)
const isWalking = ref(false)
const showBubble = ref(false)
const bubbleText = ref('')

const petEmoji = computed(() => {
  if (!props.pet) return '🥚'
  const mood = props.pet.mood || 0
  if (mood > 70) return '😺'
  if (mood > 40) return '🐱'
  return '😿'
})

// 根据等级计算宠物大小
const petSize = computed(() => {
  if (!props.pet) return 8
  const baseSize = 8
  const levelBonus = (props.pet.level - 1) * 0.5
  return Math.min(baseSize + levelBonus, 15) // 最大15rem
})

// 根据等级显示肢体
const showLevel = computed(() => {
  return props.pet?.level || 1
})

const handleInteract = () => {
  emit('interact')
  isAnimating.value = true
  isWalking.value = true
  showBubble.value = true
  bubbleText.value = `Lv.${props.pet?.level || 1} 好开心呀！`
  
  // 播放互动音效
  const audio = new Audio('/sounds/interaction.mp3')
  audio.play().catch(e => console.log('音频播放失败', e))
  
  setTimeout(() => {
    isAnimating.value = false
    isWalking.value = false
    showBubble.value = false
  }, 1500)
}

// 暴露方法给父组件调用，用于触发踩雷动画
defineExpose({
  triggerShake: () => {
    isShaking.value = true
    bubbleText.value = '哎呀！有雷！'
    showBubble.value = true
    setTimeout(() => {
      isShaking.value = false
      showBubble.value = false
    }, 1000)
  }
})
</script>

<style scoped>
.pet-container {
  display: flex;
  justify-content: center;
  margin: 2rem 0;
}

.pet-image {
  font-size: 8rem;
  cursor: pointer;
  position: relative;
  transition: transform 0.2s;
  display: inline-block;
}

.pet-body {
  display: inline-block;
  z-index: 2;
  position: relative;
}

.pet-limb {
  position: absolute;
  font-size: 0.4em;
  z-index: 1;
  animation: limbSway 2s ease-in-out infinite;
}

.left-arm {
  top: 30%;
  left: -20%;
  transform: rotate(-30deg);
}

.right-arm {
  top: 30%;
  right: -20%;
  transform: rotate(30deg);
}

.left-leg {
  bottom: 10%;
  left: -15%;
  transform: rotate(-10deg);
}

.right-leg {
  bottom: 10%;
  right: -15%;
  transform: rotate(10deg);
}

@keyframes limbSway {
  0%, 100% { transform: rotate(var(--rotation, 0deg)); }
  50% { transform: rotate(calc(var(--rotation, 0deg) + 10deg)); }
}

.pet-image:hover {
  transform: scale(1.1);
}

.bounce {
  animation: bounce 0.5s infinite alternate;
}

.shake {
  animation: shake 0.5s cubic-bezier(.36,.07,.19,.97) both;
}

.walk {
  animation: walk 1s ease-in-out infinite;
}

@keyframes walk {
  0%, 100% { transform: translateX(0) translateY(0); }
  25% { transform: translateX(-10px) translateY(-5px); }
  50% { transform: translateX(0) translateY(-10px); }
  75% { transform: translateX(10px) translateY(-5px); }
}

@keyframes bounce {
  from { transform: translateY(0); }
  to { transform: translateY(-20px); }
}

.speech-bubble {
  position: absolute;
  top: -40px;
  right: -60px;
  background: white;
  color: #333;
  padding: 8px 12px;
  border-radius: 12px;
  font-size: 1rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes shake {
  10%, 90% { transform: translate3d(-1px, 0, 0); }
  20%, 80% { transform: translate3d(2px, 0, 0); }
  30%, 50%, 70% { transform: translate3d(-4px, 0, 0); }
  40%, 60% { transform: translate3d(4px, 0, 0); }
}
</style>
