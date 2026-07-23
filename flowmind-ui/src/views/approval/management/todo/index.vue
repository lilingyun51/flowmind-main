<template>
  <div class="app-container management-todo">
    <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="84px" class="query-form">
      <el-form-item label="流程名称" prop="processName">
        <el-input
          v-model="queryParams.processName"
          placeholder="请输入流程名称"
          clearable
          style="width: 220px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>厅主管待办</span>
          <el-button type="primary" link icon="Refresh" @click="getList">刷新</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="todoList" border>
        <el-table-column label="任务编号" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ shortText(taskIdOf(row)) }}
          </template>
        </el-table-column>
        <el-table-column label="流程名称" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            {{ pick(row, ['procDefName', 'processName', 'name']) }}
          </template>
        </el-table-column>
        <el-table-column label="任务节点" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag :type="taskTagType(row)" effect="plain">{{ pick(row, ['taskName']) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="项目编号" min-width="100">
          <template #default="{ row }">
            {{ projectIdOf(row) || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="流程分类" min-width="130" show-overflow-tooltip>
          <template #default="{ row }">
            {{ pick(row, ['category']) }}
          </template>
        </el-table-column>
        <el-table-column label="流程版本" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">v{{ pick(row, ['procDefVersion', 'version'], '') || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="流程发起人" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ pick(row, ['startUserName', 'startUserNickName', 'startUserId']) }}
          </template>
        </el-table-column>
        <el-table-column label="接收时间" width="170">
          <template #default="{ row }">
            {{ pick(row, ['createTime', 'receiveTime']) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="isAcceptTask(row)" type="primary" link :disabled="!canHandle(row)" @click="openAccept(row)">
              受理通过
            </el-button>
            <el-button v-if="isReviewStartTask(row)" type="success" link :disabled="!canHandle(row)" @click="openReview(row)">
              发起{{ stageName(reviewStageOf(row)) }}
            </el-button>
            <el-button v-if="isSummaryTask(row)" type="primary" link :disabled="!canHandle(row)" @click="openSummary(row)">
              汇总意见
            </el-button>
            <el-button v-if="isDecisionTask(row)" type="warning" link :disabled="!canHandle(row)" @click="openDecision(row)">
              最终决策
            </el-button>
            <span v-if="!hasAction(row)" class="muted-text">暂无操作</span>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>

    <el-dialog v-model="acceptOpen" title="受理通过" width="520px" append-to-body>
      <el-form ref="acceptRef" :model="acceptForm" :rules="acceptRules" label-width="88px">
        <el-form-item label="项目编号">
          <el-input :model-value="acceptForm.projectId" disabled />
        </el-form-item>
        <el-form-item label="审批意见" prop="comment">
          <el-input
            v-model="acceptForm.comment"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="请输入受理意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="acceptOpen = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAccept">确定通过</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewOpen" :title="`发起${reviewForm.stageName}`" width="560px" append-to-body>
      <el-form ref="reviewRef" :model="reviewForm" :rules="reviewRules" label-width="110px">
        <el-form-item label="项目编号">
          <el-input :model-value="reviewForm.projectId" disabled />
        </el-form-item>
        <el-form-item label="评审阶段">
          <el-input :model-value="reviewForm.stageName" disabled />
        </el-form-item>
        <el-form-item label="专家用户ID" prop="expertUserIdsText">
          <el-input
            v-model="reviewForm.expertUserIdsText"
            placeholder="多个专家用英文逗号分隔，例如：102,103"
            clearable
          />
        </el-form-item>
        <el-form-item label="发起说明" prop="comment">
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="请输入发起评审说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewOpen = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitReviewStart">发起{{ reviewForm.stageName }}</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="summaryOpen" :title="`汇总${summaryForm.stageName}意见`" width="760px" append-to-body>
      <el-table :data="opinionList" border class="opinion-table" empty-text="暂无专家意见">
        <el-table-column prop="expertUserName" label="专家" width="140" show-overflow-tooltip />
        <el-table-column prop="opinionResult" label="结论" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.opinionResult === 'PASS' ? 'success' : 'warning'">{{ row.opinionResult || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="opinionContent" label="意见内容" min-width="240" show-overflow-tooltip />
        <el-table-column prop="submittedTime" label="提交时间" width="170" />
      </el-table>
      <el-form ref="summaryRef" :model="summaryForm" :rules="summaryRules" label-width="110px">
        <el-form-item label="汇总结果" prop="result">
          <el-radio-group v-model="summaryForm.result">
            <el-radio-button label="PASS">通过</el-radio-button>
            <el-radio-button label="RETURN">退回修改</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="汇总意见" prop="comment">
          <el-input
            v-model="summaryForm.comment"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="请输入意见汇总说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="summaryOpen = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitSummary">提交汇总</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="decisionOpen" title="最终决策" width="560px" append-to-body>
      <el-form ref="decisionRef" :model="decisionForm" :rules="decisionRules" label-width="110px">
        <el-form-item label="项目编号">
          <el-input :model-value="decisionForm.projectId" disabled />
        </el-form-item>
        <el-form-item label="决策结果" prop="decision">
          <el-radio-group v-model="decisionForm.decision">
            <el-radio-button label="APPROVE">同意立项</el-radio-button>
            <el-radio-button label="SUSPEND">暂停</el-radio-button>
            <el-radio-button label="TERMINATE">终止</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="决策意见" prop="comment">
          <el-input
            v-model="decisionForm.comment"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="请输入最终决策意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="decisionOpen = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitDecision">提交决策</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ApprovalManagementTodo">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  acceptProject,
  listManagementTodos,
  listProjectOpinions,
  returnProject,
  startExpertReview,
  submitManagementDecision,
  submitReviewSummary
} from '@/api/approval/workflow'

const queryRef = ref()
const acceptRef = ref()
const reviewRef = ref()
const summaryRef = ref()
const decisionRef = ref()
const loading = ref(false)
const submitLoading = ref(false)
const total = ref(0)
const todoList = ref([])
const opinionList = ref([])
const acceptOpen = ref(false)
const reviewOpen = ref(false)
const summaryOpen = ref(false)
const decisionOpen = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  processName: ''
})

const acceptForm = reactive({
  projectId: undefined,
  taskId: '',
  comment: '受理通过'
})

const reviewForm = reactive({
  projectId: undefined,
  taskId: '',
  stage: 'FEASIBILITY',
  stageName: '可研评审',
  expertUserIdsText: '102',
  comment: '发起可研评审'
})

const summaryForm = reactive({
  projectId: undefined,
  taskId: '',
  stage: 'FEASIBILITY',
  stageName: '可研评审',
  result: 'PASS',
  comment: '专家意见汇总通过'
})

const decisionForm = reactive({
  projectId: undefined,
  taskId: '',
  decision: 'APPROVE',
  comment: '同意立项'
})

const acceptRules = {
  comment: [{ required: true, message: '请输入审批意见', trigger: 'blur' }]
}

const reviewRules = {
  expertUserIdsText: [{ required: true, message: '请输入专家用户ID', trigger: 'blur' }],
  comment: [{ required: true, message: '请输入发起说明', trigger: 'blur' }]
}

const summaryRules = {
  result: [{ required: true, message: '请选择汇总结果', trigger: 'change' }],
  comment: [{ required: true, message: '请输入汇总意见', trigger: 'blur' }]
}

const decisionRules = {
  decision: [{ required: true, message: '请选择决策结果', trigger: 'change' }],
  comment: [{ required: true, message: '请输入决策意见', trigger: 'blur' }]
}

const getList = async () => {
  loading.value = true
  try {
    const res = await listManagementTodos(queryParams)
    todoList.value = res.rows || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const resetQuery = () => {
  queryRef.value?.resetFields()
  handleQuery()
}

const pick = (row, keys, fallback = '-') => {
  for (const key of keys) {
    const value = row?.[key]
    if (value !== undefined && value !== null && value !== '') {
      return value
    }
  }
  return fallback
}

const procVarsOf = (row) => {
  const vars = row?.procVars || row?.processVariables || row?.variables || {}
  if (typeof vars === 'string') {
    try {
      return JSON.parse(vars)
    } catch (error) {
      return {}
    }
  }
  return vars && typeof vars === 'object' ? vars : {}
}

const taskIdOf = (row) => pick(row, ['taskId', 'id'], '')

const projectIdOf = (row) => {
  const vars = procVarsOf(row)
  return row?.projectId || vars.projectId || vars.PROJECT_ID || ''
}

const shortText = (text) => {
  if (!text) {
    return '-'
  }
  return text.length > 16 ? `${text.slice(0, 8)}...${text.slice(-4)}` : text
}

const taskKeyOf = (row) => String(pick(row, ['taskDefKey', 'taskKey'], '')).toLowerCase()
const taskNameOf = (row) => String(pick(row, ['taskName'], ''))

const hasTask = (row, keyParts, nameParts = []) => {
  const taskKey = taskKeyOf(row)
  const taskName = taskNameOf(row)
  return keyParts.some(key => taskKey.includes(key)) || nameParts.some(name => taskName.includes(name))
}

const isAcceptTask = row => hasTask(row, ['management_accept'], ['受理申报', '管理申报'])
const isReviewStartTask = row => hasTask(row, ['start_feasibility', 'start_design', '发起'], ['发起可研评审', '发起初设评审'])
const isSummaryTask = row => hasTask(row, ['summary_feasibility', 'summary_design', 'feasibility_summary', 'design_summary'], ['汇总可研意见', '汇总初设意见'])
const isDecisionTask = row => hasTask(row, ['final_decision', 'decision'], ['最终决策'])
const hasAction = row => isAcceptTask(row) || isReviewStartTask(row) || isSummaryTask(row) || isDecisionTask(row)
const canHandle = row => Boolean(taskIdOf(row) && projectIdOf(row))

const reviewStageOf = (row) => {
  const taskKey = taskKeyOf(row)
  const taskName = taskNameOf(row)
  if (taskKey.includes('design') || taskName.includes('初设')) {
    return 'DESIGN'
  }
  return 'FEASIBILITY'
}

const stageName = stage => stage === 'DESIGN' ? '初设评审' : '可研评审'

const taskTagType = (row) => {
  if (isDecisionTask(row)) {
    return 'warning'
  }
  if (isSummaryTask(row)) {
    return 'primary'
  }
  if (isReviewStartTask(row)) {
    return 'success'
  }
  if (isAcceptTask(row)) {
    return 'warning'
  }
  return 'info'
}

const openAccept = (row) => {
  if (!canHandle(row)) {
    ElMessage.warning('当前待办缺少任务编号或项目编号，暂不能办理')
    return
  }
  acceptForm.projectId = projectIdOf(row)
  acceptForm.taskId = taskIdOf(row)
  acceptForm.comment = '受理通过'
  acceptOpen.value = true
}

const openReview = (row) => {
  if (!canHandle(row)) {
    ElMessage.warning('当前待办缺少任务编号或项目编号，暂不能发起评审')
    return
  }
  const stage = reviewStageOf(row)
  reviewForm.projectId = projectIdOf(row)
  reviewForm.taskId = taskIdOf(row)
  reviewForm.stage = stage
  reviewForm.stageName = stageName(stage)
  reviewForm.expertUserIdsText = '102'
  reviewForm.comment = `发起${reviewForm.stageName}`
  reviewOpen.value = true
}

const openSummary = async (row) => {
  if (!canHandle(row)) {
    ElMessage.warning('当前待办缺少任务编号或项目编号，暂不能汇总意见')
    return
  }
  const stage = reviewStageOf(row)
  summaryForm.projectId = projectIdOf(row)
  summaryForm.taskId = taskIdOf(row)
  summaryForm.stage = stage
  summaryForm.stageName = stageName(stage)
  summaryForm.result = 'PASS'
  summaryForm.comment = `${summaryForm.stageName}意见汇总通过`
  summaryOpen.value = true
  opinionList.value = []
  const res = await listProjectOpinions(summaryForm.projectId, { stage })
  opinionList.value = res.data || []
}

const openDecision = (row) => {
  if (!canHandle(row)) {
    ElMessage.warning('当前待办缺少任务编号或项目编号，暂不能最终决策')
    return
  }
  decisionForm.projectId = projectIdOf(row)
  decisionForm.taskId = taskIdOf(row)
  decisionForm.decision = 'APPROVE'
  decisionForm.comment = '同意立项'
  decisionOpen.value = true
}

const submitAccept = async () => {
  await acceptRef.value?.validate()
  submitLoading.value = true
  try {
    await acceptProject(acceptForm.projectId, {
      taskId: acceptForm.taskId,
      acceptResult: 'PASS',
      comment: acceptForm.comment
    })
    ElMessage.success('受理通过成功')
    acceptOpen.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

const parseExpertIds = () => reviewForm.expertUserIdsText
  .split(',')
  .map(item => Number(item.trim()))
  .filter(item => Number.isInteger(item) && item > 0)

const submitReviewStart = async () => {
  await reviewRef.value?.validate()
  const expertUserIds = parseExpertIds()
  if (!expertUserIds.length) {
    ElMessage.warning('请输入有效的专家用户ID')
    return
  }
  submitLoading.value = true
  try {
    await startExpertReview(reviewForm.projectId, {
      taskId: reviewForm.taskId,
      stage: reviewForm.stage,
      expertUserIds,
      comment: reviewForm.comment
    })
    ElMessage.success(`${reviewForm.stageName}已发起`)
    reviewOpen.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

const submitSummary = async () => {
  await summaryRef.value?.validate()
  submitLoading.value = true
  const payload = {
    taskId: summaryForm.taskId,
    stage: summaryForm.stage,
    result: summaryForm.result,
    comment: summaryForm.comment
  }
  try {
    if (summaryForm.result === 'RETURN') {
      await returnProject(summaryForm.projectId, payload)
      ElMessage.success('已退回建设单位修改')
    } else {
      await submitReviewSummary(summaryForm.projectId, payload)
      ElMessage.success('意见汇总已通过')
    }
    summaryOpen.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

const submitDecision = async () => {
  await decisionRef.value?.validate()
  submitLoading.value = true
  try {
    await submitManagementDecision(decisionForm.projectId, {
      taskId: decisionForm.taskId,
      decision: decisionForm.decision,
      comment: decisionForm.comment
    })
    ElMessage.success('最终决策已提交')
    decisionOpen.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.management-todo {
  background: #f6f8fb;
  min-height: calc(100vh - 84px);
}

.query-form {
  padding: 16px 0 0;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.opinion-table {
  margin-bottom: 16px;
}

.muted-text {
  color: #909399;
  font-size: 13px;
}
</style>
