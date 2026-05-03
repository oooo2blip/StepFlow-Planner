<template>
  <div>
    <div class="back-button" @click="$emit('back')">
      ← 返回目标列表
    </div>
    
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>
    
    <template v-else-if="goal">
      <div class="page-header">
        <div class="page-info">
          <h1>{{ goal.name }}</h1>
          <p v-if="goal.description">{{ goal.description }}</p>
          <div style="margin-top: 12px;">
            <div class="goal-progress-info">
              <span>进度</span>
              <span>{{ goal.completedSteps }} / {{ goal.totalSteps }} ({{ goal.progress.toFixed(1) }}%)</span>
            </div>
            <div class="progress-bar-container" style="margin-top: 6px; height: 12px;">
              <div class="progress-bar" :style="{ width: goal.progress + '%' }"></div>
            </div>
          </div>
        </div>
        <div class="page-actions">
          <button class="btn btn-secondary" @click="handleEditGoal">
            编辑目标
          </button>
          <button class="btn btn-primary" @click="showCreateStepModal = true">
            + 添加步骤
          </button>
        </div>
      </div>
      
      <div v-if="recommendedSteps.length > 0" class="recommended-section">
        <h3>
          ✨ 推荐下一步
        </h3>
        <div class="recommended-steps">
          <div v-for="step in recommendedSteps" :key="step.id" class="recommended-step">
            <span class="status-badge status-ready">可执行</span>
            <span>#{{ step.sortOrder + 1 }} {{ step.name }}</span>
            <button 
              v-if="step.status !== 'IN_PROGRESS'"
              class="btn btn-sm btn-primary" 
              @click="startStep(step)"
            >
              开始
            </button>
            <button 
              v-else
              class="btn btn-sm btn-primary" 
              @click="completeStep(step)"
            >
              完成
            </button>
          </div>
        </div>
      </div>
      
      <div class="steps-container">
        <div class="steps-header">
          <h2>步骤列表 ({{ steps.length }})</h2>
        </div>
        
        <div v-if="steps.length === 0" class="empty-state">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 11l3 3L22 4"/>
            <path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11"/>
          </svg>
          <h3>还没有步骤</h3>
          <p>点击"添加步骤"按钮创建你的第一个步骤</p>
        </div>
        
        <div v-else>
          <StepItem
            v-for="step in steps"
            :key="step.id"
            :step="step"
            :allSteps="steps"
            @start="startStep"
            @complete="completeStep"
            @edit="handleEditStep"
            @delete="handleDeleteStep"
          />
        </div>
      </div>
    </template>
    
    <CreateGoalModal
      :visible="showEditGoalModal"
      :goal="editingGoal"
      @close="showEditGoalModal = false"
      @submit="handleUpdateGoal"
    />
    
    <CreateStepModal
      :visible="showCreateStepModal"
      :goalId="goal?.id"
      :allSteps="steps"
      @close="showCreateStepModal = false"
      @submit="handleCreateStep"
    />
    
    <CreateStepModal
      :visible="showEditStepModal"
      :goalId="goal?.id"
      :step="editingStep"
      :allSteps="steps"
      @close="showEditStepModal = false"
      @submit="handleUpdateStep"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { goalApi, stepApi } from '../api'
import StepItem from '../components/StepItem.vue'
import CreateStepModal from '../components/CreateStepModal.vue'
import CreateGoalModal from '../components/CreateGoalModal.vue'

const props = defineProps({
  goalId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['back'])

const goal = ref(null)
const steps = ref([])
const loading = ref(true)

const showEditGoalModal = ref(false)
const showCreateStepModal = ref(false)
const showEditStepModal = ref(false)

const editingGoal = ref(null)
const editingStep = ref(null)

const recommendedSteps = computed(() => {
  return steps.value
    .filter(step => step.canExecute && step.status !== 'COMPLETED')
    .sort((a, b) => a.sortOrder - b.sortOrder)
})

const loadData = async () => {
  loading.value = true
  try {
    const [goalResponse, stepsResponse, recommendedResponse] = await Promise.all([
      goalApi.getById(props.goalId),
      stepApi.getByGoalId(props.goalId),
      stepApi.getRecommended(props.goalId)
    ])
    
    if (goalResponse.data.success) {
      goal.value = goalResponse.data.data
    }
    if (stepsResponse.data.success) {
      steps.value = stepsResponse.data.data
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    alert('加载数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})

watch(() => props.goalId, () => {
  loadData()
})

const handleEditGoal = () => {
  editingGoal.value = { ...goal.value }
  showEditGoalModal.value = true
}

const handleUpdateGoal = async (data) => {
  try {
    const response = await goalApi.update(goal.value.id, data)
    if (response.data.success) {
      showEditGoalModal.value = false
      editingGoal.value = null
      await loadData()
    }
  } catch (error) {
    console.error('更新目标失败:', error)
    alert('更新目标失败: ' + (error.response?.data?.message || error.message))
  }
}

const handleCreateStep = async (data) => {
  try {
    const response = await stepApi.create(data)
    if (response.data.success) {
      showCreateStepModal.value = false
      await loadData()
    }
  } catch (error) {
    console.error('创建步骤失败:', error)
    alert('创建步骤失败: ' + (error.response?.data?.message || error.message))
  }
}

const handleEditStep = (step) => {
  editingStep.value = { ...step }
  showEditStepModal.value = true
}

const handleUpdateStep = async (data) => {
  try {
    const response = await stepApi.update(editingStep.value.id, data)
    if (response.data.success) {
      showEditStepModal.value = false
      editingStep.value = null
      await loadData()
    }
  } catch (error) {
    console.error('更新步骤失败:', error)
    alert('更新步骤失败: ' + (error.response?.data?.message || error.message))
  }
}

const handleDeleteStep = async (step) => {
  try {
    const response = await stepApi.delete(step.id)
    if (response.data.success) {
      await loadData()
    }
  } catch (error) {
    console.error('删除步骤失败:', error)
    alert('删除步骤失败: ' + (error.response?.data?.message || error.message))
  }
}

const startStep = async (step) => {
  try {
    const response = await stepApi.update(step.id, { status: 'IN_PROGRESS' })
    if (response.data.success) {
      await loadData()
    }
  } catch (error) {
    console.error('开始步骤失败:', error)
    alert('开始步骤失败: ' + (error.response?.data?.message || error.message))
  }
}

const completeStep = async (step) => {
  try {
    const response = await stepApi.update(step.id, { status: 'COMPLETED' })
    if (response.data.success) {
      await loadData()
    }
  } catch (error) {
    console.error('完成步骤失败:', error)
    alert('完成步骤失败: ' + (error.response?.data?.message || error.message))
  }
}
</script>