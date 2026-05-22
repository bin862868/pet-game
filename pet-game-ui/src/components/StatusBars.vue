<template>
  <div class="status-bars">
    <div class="status-item">
      <span>饱食度:</span>
      <div class="progress-bg">
        <div 
          class="progress-fill hunger" 
          :style="{ width: (pet?.hunger || 0) + '%' }"
        ></div>
      </div>
      <span>{{ pet?.hunger || 0 }}%</span>
    </div>
    
    <div class="status-item">
      <span>口渴值:</span>
      <div class="progress-bg">
        <div 
          class="progress-fill thirst" 
          :style="{ width: (pet?.thirst || 0) + '%' }"
        ></div>
      </div>
      <span>{{ pet?.thirst || 0 }}%</span>
    </div>
    
    <div class="status-item">
      <span>心情值:</span>
      <div class="progress-bg">
        <div 
          class="progress-fill mood" 
          :style="{ width: (pet?.mood || 0) + '%' }"
        ></div>
      </div>
      <span>{{ pet?.mood || 0 }}%</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  pet: Object
})
</script>

<style scoped>
.status-bars {
  max-width: 400px;
  margin: 0 auto 2rem;
  background: rgba(255, 255, 255, 0.1);
  padding: 1.5rem;
  border-radius: 16px;
}

.status-item {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;
  gap: 1rem;
}

.status-item span:first-child {
  width: 60px;
  text-align: right;
  font-size: 0.9rem;
}

.progress-bg {
  flex: 1;
  height: 12px;
  background: #e0e0e0;
  border-radius: 6px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  transition: width 0.5s ease;
}

.hunger { background: linear-gradient(90deg, #ff9a9e, #fad0c4); }
.thirst { background: linear-gradient(90deg, #a1c4fd, #c2e9fb); }
.mood { background: linear-gradient(90deg, #fbc2eb, #a6c1ee); }
</style>
