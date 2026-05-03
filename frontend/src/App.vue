<template>
  <div class="app-container">
    <GoalListView 
      v-if="currentView === 'list'"
      @view-goal="handleViewGoal"
    />
    <GoalDetailView 
      v-else-if="currentView === 'detail'"
      :goalId="selectedGoalId"
      @back="handleBack"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import GoalListView from './views/GoalListView.vue'
import GoalDetailView from './views/GoalDetailView.vue'

const currentView = ref('list')
const selectedGoalId = ref(null)

const handleViewGoal = (goal) => {
  selectedGoalId.value = goal.id
  currentView.value = 'detail'
}

const handleBack = () => {
  currentView.value = 'list'
  selectedGoalId.value = null
}
</script>