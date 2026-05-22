<template>
  <div class="control-panel">
    <button @click="$emit('feed')" class="btn btn-feed">
      🍖 喂食
    </button>
    <button @click="$emit('drink')" class="btn btn-drink">
      💧 喂水
    </button>
  </div>
</template>

<script setup>
defineEmits(['feed', 'drink'])
</script>

<style scoped>
.control-panel {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-top: 2rem;
}

.btn {
  padding: 12px 32px;
  font-size: 1.1rem;
  border: none;
  border-radius: 24px;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: bold;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0,0,0,0.2);
}

.btn:active {
  transform: translateY(0);
}

.btn-feed {
  background: linear-gradient(135deg, #fa709a, #fee140);
  color: white;
}

.btn-drink {
  background: linear-gradient(135deg, #30cfd0, #330867);
  color: white;
}
</style>
