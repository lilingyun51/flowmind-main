<template>
  <div class="app-container management-board">
    <el-row :gutter="16" class="summary-row">
      <el-col v-for="item in summaryCards" :key="item.key" :xs="12" :sm="8" :md="6" :lg="6" :xl="3">
        <el-card shadow="never" class="summary-card">
          <div class="summary-label">{{ item.label }}</div>
          <div class="summary-value">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="content-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="never">
          <template #header>
            <span>项目阶段分布</span>
          </template>
          <el-table :data="stageRows" border>
            <el-table-column prop="label" label="阶段" />
            <el-table-column prop="value" label="数量" width="120" align="center" />
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card shadow="never">
          <template #header>
            <span>预警概览</span>
          </template>
          <div class="warning-list">
            <div class="warning-item green">
              <span>正常</span>
              <strong>{{ board.warning.green }}</strong>
            </div>
            <div class="warning-item yellow">
              <span>临期</span>
              <strong>{{ board.warning.yellow }}</strong>
            </div>
            <div class="warning-item red">
              <span>超期</span>
              <strong>{{ board.warning.red }}</strong>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="recent-card">
      <template #header>
        <div class="card-header">
          <span>最近项目</span>
          <el-button type="primary" link icon="Refresh" @click="loadBoard">刷新</el-button>
        </div>
      </template>
      <el-table v-loading="loading" :data="board.recentProjects" border>
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="constructionUnitName" label="建设单位" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="当前状态" width="150">
          <template #default="scope">
            <el-tag>{{ formatStatus(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="stage" label="当前阶段" width="140" />
        <el-table-column prop="createTime" label="申报时间" width="180" />
        <el-table-column prop="currentTaskId" label="当前任务" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="handleViewProcess(scope.row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup name="ApprovalManagementBoard">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getManagementBoard } from '@/api/approval/management/board'

const loading = ref(false)
const router = useRouter()

const board = reactive({
  projectTotal: 0,
  pendingAccept: 0,
  feasibilityReviewing: 0,
  designReviewing: 0,
  approved: 0,
  returned: 0,
  suspended: 0,
  terminated: 0,
  warning: {
    green: 0,
    yellow: 0,
    red: 0
  },
  recentProjects: []
})

const summaryCards = computed(() => [
  { key: 'projectTotal', label: '项目总数', value: board.projectTotal },
  { key: 'pendingAccept', label: '待受理', value: board.pendingAccept },
  { key: 'feasibilityReviewing', label: '可研评审中', value: board.feasibilityReviewing },
  { key: 'designReviewing', label: '初设评审中', value: board.designReviewing },
  { key: 'approved', label: '已立项', value: board.approved },
  { key: 'returned', label: '已退回', value: board.returned },
  { key: 'suspended', label: '暂停', value: board.suspended },
  { key: 'terminated', label: '终止', value: board.terminated }
])

const stageRows = computed(() => [
  { label: '待受理', value: board.pendingAccept },
  { label: '可研评审', value: board.feasibilityReviewing },
  { label: '初设评审', value: board.designReviewing },
  { label: '已立项', value: board.approved },
  { label: '已退回', value: board.returned },
  { label: '暂停', value: board.suspended },
  { label: '终止', value: board.terminated }
])

const statusText = {
  DRAFT: '草稿',
  SUBMITTED: '已提交',
  FEASIBILITY_REVIEW: '可研评审中',
  FEASIBILITY_RETURNED: '可研退回',
  DESIGN_REVIEW: '初设评审中',
  DESIGN_RETURNED: '初设退回',
  APPROVED: '已立项',
  SUSPENDED: '暂停',
  TERMINATED: '终止',
  ARCHIVED: '已归档'
}

const loadBoard = async () => {
  loading.value = true
  try {
    const res = await getManagementBoard()
    Object.assign(board, {
      projectTotal: res.data?.projectTotal || 0,
      pendingAccept: res.data?.pendingAccept || 0,
      feasibilityReviewing: res.data?.feasibilityReviewing || 0,
      designReviewing: res.data?.designReviewing || 0,
      approved: res.data?.approved || 0,
      returned: res.data?.returned || 0,
      suspended: res.data?.suspended || 0,
      terminated: res.data?.terminated || 0,
      warning: {
        green: res.data?.warning?.green || 0,
        yellow: res.data?.warning?.yellow || 0,
        red: res.data?.warning?.red || 0
      },
      recentProjects: res.data?.recentProjects || []
    })
  } catch (error) {
    ElMessage.error('获取项目综合看板失败')
  } finally {
    loading.value = false
  }
}

const formatStatus = (status) => {
  return statusText[status] || status || '-'
}

const handleViewProcess = (row) => {
  if (!row?.processInstanceId) {
    ElMessage.warning('该项目暂无流程流转记录')
    return
  }

  const query = {}
  if (row.currentTaskId) {
    query.taskId = row.currentTaskId
  }
  if (row.projectName) {
    query.projectName = row.projectName
  }

  router.push({
    path: '/traffic-project/approval/approval/board/process/' + row.processInstanceId,
    query
  })
}

onMounted(() => {
  loadBoard()
})
</script>

<style scoped>
.management-board {
  background: #f6f8fb;
  min-height: calc(100vh - 84px);
}

.summary-row {
  margin-bottom: 16px;
}

.summary-card {
  margin-bottom: 16px;
}

.summary-label {
  color: #606266;
  font-size: 13px;
  line-height: 20px;
}

.summary-value {
  color: #1f2d3d;
  font-size: 28px;
  font-weight: 600;
  line-height: 38px;
  margin-top: 8px;
}

.content-row {
  margin-bottom: 16px;
}

.warning-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.warning-item {
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 18px;
  min-height: 96px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.warning-item span {
  color: #606266;
  font-size: 14px;
}

.warning-item strong {
  font-size: 30px;
  line-height: 36px;
}

.warning-item.green strong {
  color: #18a058;
}

.warning-item.yellow strong {
  color: #d48806;
}

.warning-item.red strong {
  color: #cf1322;
}

.recent-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
