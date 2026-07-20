<template>
  <div class="app-container expert-review-todo">
    <el-form v-show="showSearch" ref="queryRef" :model="queryParams" :inline="true">
      <el-form-item label="项目名称" prop="projectName">
        <el-input
          v-model="queryParams.projectName"
          placeholder="请输入项目名称"
          clearable
          style="width: 220px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="评审阶段" prop="stage">
        <el-select v-model="queryParams.stage" placeholder="请选择评审阶段" clearable style="width: 180px">
          <el-option label="可研评审" value="FEASIBILITY_REVIEW" />
          <el-option label="初设评审" value="DESIGN_REVIEW" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button plain icon="Refresh" @click="getList">刷新</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-switch
          v-model="queryParams.mock"
          active-text="模拟列表"
          inactive-text="空列表"
          @change="handleQuery"
        />
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="taskList" empty-text="暂无专家评审待办">
      <el-table-column label="任务编号" prop="taskId" min-width="150" show-overflow-tooltip />
      <el-table-column label="项目编号" prop="projectCode" width="160" show-overflow-tooltip />
      <el-table-column label="项目名称" prop="projectName" min-width="220" show-overflow-tooltip />
      <el-table-column label="建设单位" prop="constructionUnitName" min-width="180" show-overflow-tooltip />
      <el-table-column label="评审阶段" prop="stage" width="120">
        <template #default="scope">
          <el-tag>{{ formatStage(scope.row.stage) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="材料数" prop="materialCount" width="90" align="center" />
      <el-table-column label="截止时间" prop="dueTime" width="170" />
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleDetail(scope.row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty
      v-if="!loading && taskList.length === 0"
      description="暂无专家评审待办"
      class="empty-state"
    />

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script setup name="ApprovalExpertReviewTodo">
import { listExpertReviewTasks } from '@/api/approval/expert'

const router = useRouter()
const { proxy } = getCurrentInstance()

const loading = ref(false)
const showSearch = ref(true)
const taskList = ref([])
const total = ref(0)

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    projectName: undefined,
    stage: undefined,
    mock: false
  }
})

const { queryParams } = toRefs(data)

function formatStage(stage) {
  const stageMap = {
    FEASIBILITY_REVIEW: '可研评审',
    DESIGN_REVIEW: '初设评审'
  }
  return stageMap[stage] || stage || '-'
}

function getList() {
  loading.value = true
  listExpertReviewTasks(queryParams.value).then(response => {
    taskList.value = response.rows || []
    total.value = response.total || 0
  }).finally(() => {
    loading.value = false
  })
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm('queryRef')
  queryParams.value.mock = false
  handleQuery()
}

function handleDetail(row) {
  router.push({
    path: '/approval/expert/reviewtodo/detail/' + row.taskId
  })
}

getList()
</script>

<style scoped>
.empty-state {
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  margin-top: 16px;
}
</style>
