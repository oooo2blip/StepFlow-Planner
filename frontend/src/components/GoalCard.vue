<template>
  <div class="card goal-card" @click="$emit('select', goal)">
    <div class="card-header goal-card-header">
      <div>
        <h3>{{ goal.name }}</h3>
        <div class="goal-card-description" v-if="goal.description">
          {{ truncateText(goal.description, 100) }}
        </div>
      </div>
      <div class="goal-actions" @click.stop>
        <button class="btn btn-sm btn-secondary" @click="$emit('edit', goal)">
          编辑
        </button>
        <button class="btn btn-sm btn-danger" @click="handleDelete">
          删除
        </button>
      </div>
    </div>
    <div class="card-body">
      <div class="goal-progress">
        <div class="goal-progress-info">
          <span>进度</span>
          <span>{{ goal.completedSteps }} / {{ goal.totalSteps }}</span>
        </div>
        <div class="progress-bar-container">
          <div class="progress-bar" :style="{ width: goal.progress + '%' }"></div>
        </div>
        <div style="margin-top: 4px; font-size: 12px; color: var(--text-secondary);">
          {{ goal.progress.toFixed(1) }}%
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  goal: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['select', 'edit', 'delete', 'refresh'])

const truncateText = (text, maxLength) => {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

const handleDelete = async () => {
  if (confirm(`确定要删除目标 "${props.goal.name}" 吗？`)) {
    emit('delete', props.goal)
  }
}
</script>