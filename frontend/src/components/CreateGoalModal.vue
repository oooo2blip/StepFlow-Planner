<template>
  <div v-if="visible" class="modal-overlay" @click.self="$emit('close')">
    <div class="modal">
      <div class="modal-header">
        <h2>{{ isEdit ? '编辑目标' : '创建目标' }}</h2>
        <button class="modal-close" @click="$emit('close')">&times;</button>
      </div>
      <div class="modal-body">
        <div class="form-group">
          <label class="form-label">目标名称 *</label>
          <input 
            type="text" 
            class="form-input" 
            v-model="form.name" 
            placeholder="请输入目标名称"
          />
        </div>
        <div class="form-group">
          <label class="form-label">描述</label>
          <textarea 
            class="form-input form-textarea" 
            v-model="form.description" 
            placeholder="请输入目标描述"
          ></textarea>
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
import { ref, watch } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  goal: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close', 'submit'])

const isEdit = ref(false)

const form = ref({
  name: '',
  description: ''
})

watch(() => props.visible, (val) => {
  if (val) {
    isEdit.value = !!props.goal
    if (props.goal) {
      form.value.name = props.goal.name || ''
      form.value.description = props.goal.description || ''
    } else {
      form.value.name = ''
      form.value.description = ''
    }
  }
})

const handleSubmit = () => {
  if (!form.value.name.trim()) return
  emit('submit', { ...form.value })
}
</script>