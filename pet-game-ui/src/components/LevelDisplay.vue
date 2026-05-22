<template>
  <div class="level-display">
    <div class="level-badge">
      <span class="level-icon">⭐</span>
      <span class="level-text">Lv.{{ pet?.level || 1 }}</span>
    </div>
    <div class="exp-bar-container">
      <div class="exp-bar" :style="{ width: expPercentage + '%' }"></div>
      <span class="exp-text">{{ pet?.exp || 0 }} / {{ pet?.maxExp || 100 }} EXP</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  pet: Object
})

const expPercentage = computed(() => {
  if (!props.pet || !props.pet.maxExp) return 0
  return Math.min((props.pet.exp / props.pet.maxExp) * 100, 100)
})
</script>

<style scoped>
.level-display {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 1rem;
  justify-content: center;
}

.level-badge {
  background: linear-gradient(135deg, #FFD700, #FFA500);
  padding: 8px 16px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 4px 12px rgba(255, 215, 0, 0.4);
  animation: levelPulse 2s ease-in-out infinite;
}

@keyframes levelPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.level-icon {
  font-size: 1.5rem;
}

.level-text {
  color: white;
  font-weight: bold;
  font-size: 1.2rem;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.3);
}

.exp-bar-container {
  flex: 1;
  max-width: 300px;
  height: 24px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  position: relative;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.exp-bar {
  height: 100%;
  background: linear-gradient(90deg, #00FF88, #00CC6A);
  border-radius: 12px;
  transition: width 0.5s ease-out;
  box-shadow: 0 0 10px rgba(0, 255, 136, 0.5);
}

.exp-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: white;
  font-size: 0.85rem;
  font-weight: bold;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.5);
  z-index: 1;
}
</style>
