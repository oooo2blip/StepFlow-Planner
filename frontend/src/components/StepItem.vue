<template>
  <div 
    class="step-item" 
    :class="{ 
      'can-execute': step.canExecute && step.status !== 'COMPLETED',
      'is-completed': step.status === 'COMPLETED'
    }"
  >
    <div class="step-header">
      <div class="step-title">
        <span class="step-sort-order">#{{ step.sortOrder + 1 }}</span>
        <span>{{ step.name }}</span>
      </div>
      <span :class="['status-badge', 'status-' + statusClass]">
        {{ statusText }}
      </span>
    </div>
    
    <div v-if="step.description" class="step-description">
      {{ step.description }}
    </div>
    
    <div class="step-footer">
      <div class="step-dependencies">
        <template v-if="prerequisiteSteps.length > 0">
          <span>前置依赖：</span>
          <span 
            v-for="prereq in prerequisiteSteps" 
            :key="prereq.id"
            class="dependency-badge"
          >
            {{ prereq.name }}
            <span :class="['status-badge', 'status-' + getStatusClass(prereq.status)]" style="margin-left: 4px; padding: 1px 6px; font-size: 10px;">
              {{ getStatusText(prereq.status) }}
            </span>
          </span>
        </template>
        <span v-else style="color: var(--text-secondary);">无前置依赖</span>
      </div>
      
      <div class="step-actions">
        <template v-if="step.status !== 'COMPLETED'">
          <button 
            v-if="step.canExecute && step.status !== 'IN_PROGRESS'"
            class="btn btn-sm btn-primary" 
            @click="$emit('start', step)"
          >
            开始
          </button>
          <button 
            v-if="step.status === 'IN_PROGRESS'"
            class="btn btn-sm btn-primary" 
            @click="$emit('complete', step)"
          >
            完成
          </button>
        </template>
        <button class="btn btn-sm btn-secondary" @click="$emit('edit', step)">
          编辑
        </button>
        <button class="btn btn-sm btn-danger" @click="handleDelete">
          删除
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  step: {
    type: Object,
    required: true
  },
  allSteps: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['start', 'complete', 'edit', 'delete'])

const statusClass = computed(() => {
  return props.step.status?.toLowerCase().replace('_', '-') || 'not-started'
})

const statusText = computed(() => {
  const statusMap = {
    'NOT_STARTED': '未开始',
    'READY': '可执行',
    'IN_PROGRESS': '进行中',
    'COMPLETED': '已完成'
  }
  return statusMap[props.step.status] || '未知'
})

const prerequisiteSteps = computed(() => {
  return props.allSteps.filter(step => 
    (props.step.prerequisiteStepIds || []).includes(step.id)
  )
})

const getStatusClass = (status) => {
  return status?.toLowerCase().replace('_', '-') || 'not-started'
}

const getStatusText = (status) => {
  const statusMap = {
    'NOT_STARTED': '未开始',
    'READY': '可执行',
    'IN_PROGRESS': '进行中',
    'COMPLETED': '已完成'
  }
  return statusMap[status] || '未知'
}

const handleDelete = () => {
  if (confirm(`确定要删除步骤 "${props.step.name}" 吗？`)) {
    emit('delete', props.step)
  }
}
</script>