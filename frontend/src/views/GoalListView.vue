<template>
  <div>
    <div class="header">
      <h1>📋 步骤流规划器</h1>
      <p>管理你的目标和步骤，实现高效的任务规划</p>
    </div>
    
    <button class="btn btn-primary add-goal-btn" @click="showCreateModal = true">
      + 创建新目标
    </button>
    
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>
    
    <div v-else-if="goals.length === 0" class="empty-state">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/>
      </svg>
      <h3>还没有目标</h3>
      <p>点击上方按钮创建你的第一个目标</p>
    </div>
    
    <div v-else class="goals-grid">
      <GoalCard
        v-for="goal in goals"
        :key="goal.id"
        :goal="goal"
        @select="handleSelectGoal"
        @edit="handleEditGoal"
        @delete="handleDeleteGoal"
      />
    </div>
    
    <CreateGoalModal
      :visible="showCreateModal"
      @close="showCreateModal = false"
      @submit="handleCreateGoal"
    />
    
    <CreateGoalModal
      :visible="showEditModal"
      :goal="editingGoal"
      @close="showEditModal = false"
      @submit="handleUpdateGoal"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { goalApi } from '../api'
import GoalCard from '../components/GoalCard.vue'
import CreateGoalModal from '../components/CreateGoalModal.vue'

const emit = defineEmits(['view-goal'])

const goals = ref([])
const loading = ref(true)
const showCreateModal = ref(false)
const showEditModal = ref(false)
const editingGoal = ref(null)

const loadGoals = async () => {
  loading.value = true
  try {
    const response = await goalApi.getAll()
    if (response.data.success) {
      goals.value = response.data.data
    }
  } catch (error) {
    console.error('加载目标失败:', error)
    alert('加载目标失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadGoals()
})

const handleSelectGoal = (goal) => {
  emit('view-goal', goal)
}

const handleEditGoal = (goal) => {
  editingGoal.value = { ...goal }
  showEditModal.value = true
}

const handleDeleteGoal = async (goal) => {
  try {
    const response = await goalApi.delete(goal.id)
    if (response.data.success) {
      await loadGoals()
    }
  } catch (error) {
    console.error('删除目标失败:', error)
    alert('删除目标失败: ' + (error.response?.data?.message || error.message))
  }
}

const handleCreateGoal = async (data) => {
  try {
    const response = await goalApi.create(data)
    if (response.data.success) {
      showCreateModal.value = false
      await loadGoals()
    }
  } catch (error) {
    console.error('创建目标失败:', error)
    alert('创建目标失败: ' + (error.response?.data?.message || error.message))
  }
}

const handleUpdateGoal = async (data) => {
  try {
    const response = await goalApi.update(editingGoal.value.id, data)
    if (response.data.success) {
      showEditModal.value = false
      editingGoal.value = null
      await loadGoals()
    }
  } catch (error) {
    console.error('更新目标失败:', error)
    alert('更新目标失败: ' + (error.response?.data?.message || error.message))
  }
}
</script>