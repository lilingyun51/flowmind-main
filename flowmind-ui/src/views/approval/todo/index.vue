<template>
  <div class="app-container approval-placeholder">
    <el-empty description="审批待办页面待接入">
      <el-button type="primary" @click="goOaTodo">打开流程待办</el-button>
    </el-empty>
  </div>
</template>

<script setup name="ApprovalTodo">
const router = useRouter()

function goOaTodo() {
  router.push('/oa/task/todo')
}
</script>

<style scoped>
.approval-placeholder {
  min-height: 360px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
