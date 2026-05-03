<template>
  <div v-if="visible" class="modal-overlay" @click.self="$emit('close')">
    <div class="modal">
      <div class="modal-header">
        <h2>{{ isEdit ? '编辑步骤' : '创建步骤' }}</h2>
        <button class="modal-close" @click="$emit('close')">&times;</button>
      </div>
      <div class="modal-body">
        <div class="form-group">
          <label class="form-label">步骤名称 *</label>
          <input 
            type="text" 
            class="form-input" 
            v-model="form.name" 
            placeholder="请输入步骤名称"
          />
        </div>
        <div class="form-group">
          <label class="form-label">描述</label>
          <textarea 
            class="form-input form-textarea" 
            v-model="form.description" 
            placeholder="请输入步骤描述"
          ></textarea>
        </div>
        <div class="form-group">
          <label class="form-label">排序</label>
          <input 
            type="number" 
            class="form-input" 
            v-model.number="form.sortOrder" 
            min="0"
            placeholder="请输入排序序号"
          />
          <span style="font-size: 12px; color: var(--text-secondary);">数字越小越靠前</span>
        </div>
        <div class="form-group">
          <label class="form-label">前置依赖步骤</label>
          <div class="multi-select">
            <div 
              class="multi-select-trigger" 
              :class="{ open: dropdownOpen }"
              @click="dropdownOpen = !dropdownOpen"
            >
              <div class="multi-select-tags">
                <template v-if="selectedPrerequisites.length > 0">
                  <span 
                    v-for="prereq in selectedPrerequisites" 
                    :key="prereq.id"
                    class="multi-select-tag"
                  >
                    {{ prereq.name }}
                    <button 
                      type="button"
                      @click.stop="removePrerequisite(prereq.id)"
                    >&times;</button>
                  </span>
                </template>
                <span v-else style="color: var(--text-secondary);">选择前置依赖步骤（可选）</span>
              </div>
              <span>▼</span>
            </div>
            <div v-if="dropdownOpen" class="multi-select-dropdown">
              <div 
                v-for="step in availableSteps" 
                :key="step.id"
                class="multi-select-option"
                :class="{ selected: isPrerequisiteSelected(step.id) }"
                @click="togglePrerequisite(step)"
              >
                <input 
                  type="checkbox" 
                  :checked="isPrerequisiteSelected(step.id)"
                  @click.stop
                />
                <span>{{ step.name }}</span>
              </div>
              <div v-if="availableSteps.length === 0" class="multi-select-option" style="color: var(--text-secondary);">
                没有可用的前置步骤
              </div>
            </div>
          </div>
        </div>
        <div v-if="isEdit" class="form-group">
          <label class="form-label">状态</label>
          <select class="form-input" v-model="form.status">
            <option value="NOT_STARTED">未开始</option>
            <option value="READY">可执行</option>
            <option value="IN_PROGRESS">进行中</option>
            <option value="COMPLETED">已完成</option>
          </select>
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn btn-secondary" @click="$emit('close')">取消</button>
        <button class="btn btn-primary" @click="handleSubmit" :disabled="!form.name">
          {{ isEdit ? '保存' : '创建' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  goalId: {
    type: Number,
    default: null
  },
  step: {
    type: Object,
    default: null
  },
  allSteps: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['close', 'submit'])

const isEdit = ref(false)
const dropdownOpen = ref(false)
const selectedPrerequisites = ref([])

const form = ref({
  name: '',
  description: '',
  sortOrder: 0,
  status: 'NOT_STARTED',
  prerequisiteStepIds: []
})

const availableSteps = computed(() => {
  const currentStepId = props.step?.id
  return props.allSteps.filter(step => step.id !== currentStepId)
})

watch(() => props.visible, (val) => {
  if (val) {
    isEdit.value = !!props.step
    dropdownOpen.value = false
    
    if (props.step) {
      form.value.name = props.step.name || ''
      form.value.description = props.step.description || ''
      form.value.sortOrder = props.step.sortOrder ?? 0
      form.value.status = props.step.status || 'NOT_STARTED'
      
      selectedPrerequisites.value = props.allSteps.filter(step => 
        (props.step.prerequisiteStepIds || []).includes(step.id)
      )
      form.value.prerequisiteStepIds = props.step.prerequisiteStepIds || []
    } else {
      form.value.name = ''
      form.value.description = ''
      form.value.sortOrder = props.allSteps.length
      form.value.status = 'NOT_STARTED'
      form.value.prerequisiteStepIds = []
      selectedPrerequisites.value = []
    }
  }
}, { immediate: true })

const isPrerequisiteSelected = (stepId) => {
  return form.value.prerequisiteStepIds.includes(stepId)
}

const togglePrerequisite = (step) => {
  const index = form.value.prerequisiteStepIds.indexOf(step.id)
  if (index > -1) {
    form.value.prerequisiteStepIds.splice(index, 1)
    selectedPrerequisites.value = selectedPrerequisites.value.filter(s => s.id !== step.id)
  } else {
    form.value.prerequisiteStepIds.push(step.id)
    selectedPrerequisites.value.push(step)
  }
}

const removePrerequisite = (stepId) => {
  const index = form.value.prerequisiteStepIds.indexOf(stepId)
  if (index > -1) {
    form.value.prerequisiteStepIds.splice(index, 1)
    selectedPrerequisites.value = selectedPrerequisites.value.filter(s => s.id !== stepId)
  }
}

const handleSubmit = () => {
  if (!form.value.name.trim()) return
  
  const submitData = {
    ...form.value,
    goalId: props.goalId
  }
  
  emit('submit', submitData)
}
</script>