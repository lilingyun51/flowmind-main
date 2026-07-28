<template>
  <div class="app-container expert-review-detail">
    <el-page-header content="评审任务详情" @back="goBack" />

    <el-alert
      v-if="isResubmitReview"
      class="resubmit-alert"
      :title="resubmitAlertTitle"
      type="warning"
      show-icon
      :closable="false"
    />

    <el-row :gutter="16" class="mt16">
      <el-col :xs="24" :lg="16">
        <el-card shadow="never">
          <template #header>
            <span>项目基础信息</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="项目编号">{{ detail.projectCode || '-' }}</el-descriptions-item>
            <el-descriptions-item label="项目名称">{{ detail.projectName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="项目类型">{{ detail.projectType || '-' }}</el-descriptions-item>
            <el-descriptions-item label="建设单位">{{ detail.constructionUnitName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="评审阶段">
              <el-tag :type="stageTagType(detail)">{{ formatStage(detail) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="任务名称">{{ detail.taskName || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card v-if="isResubmitReview" shadow="never" class="mt16">
          <template #header>
            <span>退回与补正信息</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="补正阶段">{{ resubmitStageLabel(detail) }}</el-descriptions-item>
            <el-descriptions-item label="补正说明">{{ detail.correctionComment || '-' }}</el-descriptions-item>
          </el-descriptions>
          <el-table :data="detail.returnOpinions || []" border empty-text="暂无退回意见" class="return-opinion-table">
            <el-table-column label="专家" prop="expertUserName" width="140" show-overflow-tooltip />
            <el-table-column label="结论" prop="opinionResult" width="100" align="center">
              <template #default="scope">
                <el-tag :type="opinionResultTagType(scope.row.opinionResult)">
                  {{ opinionResultLabel(scope.row.opinionResult) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="退回意见" prop="opinionContent" min-width="260" show-overflow-tooltip />
            <el-table-column label="提交时间" prop="submittedTime" width="170">
              <template #default="scope">{{ formatDateTime(scope.row.submittedTime) }}</template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card shadow="never" class="mt16">
          <template #header>
            <span>项目材料</span>
          </template>
          <el-table v-loading="loading" :data="detail.materials || []" empty-text="暂无材料">
            <el-table-column label="材料类型" prop="materialType" min-width="150" />
            <el-table-column label="材料名称" prop="materialName" min-width="220" show-overflow-tooltip />
            <el-table-column label="文件名" prop="fileName" min-width="180" show-overflow-tooltip />
            <el-table-column label="上传时间" prop="uploadedTime" width="180" />
            <el-table-column label="操作" width="120" align="center">
              <template #default="scope">
                <el-button
                  link
                  type="primary"
                  :disabled="!scope.row.fileUrl"
                  @click="openMaterial(scope.row)"
                >
                  查看
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="opinion-card">
          <template #header>
            <span>评审意见</span>
          </template>
          <el-form ref="opinionRef" :model="opinionForm" :rules="rules" label-position="top">
            <el-form-item label="评审结论" prop="opinionResult">
              <el-radio-group v-model="opinionForm.opinionResult">
                <el-radio-button label="PASS">通过</el-radio-button>
                <el-radio-button label="RETURN">退回修改</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="评审意见" prop="opinionContent">
              <el-input
                v-model="opinionForm.opinionContent"
                type="textarea"
                :rows="8"
                maxlength="1000"
                show-word-limit
                placeholder="请输入专家评审意见"
              />
            </el-form-item>
            <div class="form-actions">
              <el-button type="primary" :loading="submitting" @click="handleSubmit">提交意见</el-button>
              <el-button @click="goBack">返回</el-button>
            </div>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="ApprovalExpertReviewDetail">
import { getExpertReviewTaskDetail, submitExpertReviewOpinion } from '@/api/approval/expert'
import useTagsViewStore from '@/store/modules/tagsView'

const route = useRoute()
const router = useRouter()
const { proxy } = getCurrentInstance()
const tagsViewStore = useTagsViewStore()
const REVIEW_TODO_PATH = '/traffic-project/approval/expert/reviewtodo'

const loading = ref(false)
const submitting = ref(false)
const detail = ref({})
const opinionRef = ref()
const opinionForm = reactive({
  opinionResult: 'PASS',
  opinionContent: ''
})
const rules = {
  opinionResult: [{ required: true, message: '请选择评审结论', trigger: 'change' }],
  opinionContent: [{ required: true, message: '请输入评审意见', trigger: 'blur' }]
}

const isResubmitReview = computed(() => Boolean(detail.value?.resubmitFlag))
const resubmitAlertTitle = computed(() => {
  if (!isResubmitReview.value) {
    return ''
  }
  if (detail.value?.resubmitStage === 'DESIGN') {
    return '该项目为专家初设评审退回后再次提交，请重点核对补正说明、上一轮退回意见和更新材料'
  }
  return '该项目为专家可研评审退回后再次提交，请重点核对补正说明、上一轮退回意见和更新材料'
})

function formatStage(rowOrStage) {
  const row = typeof rowOrStage === 'object' && rowOrStage !== null ? rowOrStage : null
  if (row?.resubmitFlag) {
    return row.resubmitStage === 'DESIGN' ? '初设复评' : '可研复评'
  }
  const stage = row ? row.stage : rowOrStage
  const stageMap = {
    FEASIBILITY: '可研评审',
    FEASIBILITY_REVIEW: '可研评审',
    DESIGN: '初设评审',
    DESIGN_REVIEW: '初设评审'
  }
  return stageMap[stage] || stage || '-'
}

function stageTagType(row) {
  if (row?.resubmitFlag) {
    return row.resubmitStage === 'DESIGN' ? 'danger' : 'warning'
  }
  return 'warning'
}

function resubmitStageLabel(row) {
  if (row?.resubmitStageName) {
    return row.resubmitStageName
  }
  return row?.resubmitStage === 'DESIGN' ? '初设补正' : '可研补正'
}

function opinionResultLabel(result) {
  const resultMap = {
    PASS: '通过',
    RETURN: '退回修改'
  }
  return resultMap[result] || result || '-'
}

function opinionResultTagType(result) {
  return result === 'PASS' ? 'success' : result === 'RETURN' ? 'warning' : 'info'
}

function formatDateTime(value) {
  if (!value) {
    return '-'
  }
  if (typeof value === 'string') {
    return value.replace('T', ' ').slice(0, 19)
  }
  return value
}

function getTaskId() {
  return route.params.taskId || route.query.taskId
}

function getDetail() {
  const taskId = getTaskId()
  if (!taskId) {
    proxy.$modal.msgWarning('缺少评审任务编号')
    return
  }
  loading.value = true
  getExpertReviewTaskDetail(taskId).then(response => {
    detail.value = response.data || {}
  }).finally(() => {
    loading.value = false
  })
}

function openMaterial(row) {
  if (row.fileUrl) {
    window.open(row.fileUrl, '_blank')
  }
}

function handleSubmit() {
  opinionRef.value.validate(valid => {
    if (!valid || submitting.value) {
      return
    }
    submitting.value = true
    submitExpertReviewOpinion(getTaskId(), {
      projectId: detail.value.projectId,
      stage: detail.value.stage,
      opinionResult: opinionForm.opinionResult,
      opinionContent: opinionForm.opinionContent
    }).then(() => {
      proxy.$modal.msgSuccess('提交成功')
      return backToTodoList(true)
    }).finally(() => {
      submitting.value = false
    })
  })
}

function goBack() {
  backToTodoList()
}

function backToTodoList(closeCurrent = false) {
  const navigate = () => router.replace({
    path: REVIEW_TODO_PATH,
    query: { refresh: Date.now() }
  })
  if (closeCurrent) {
    return tagsViewStore.delView(route).then(navigate)
  }
  return navigate()
}

getDetail()
</script>

<style scoped>
.expert-review-detail :deep(.el-page-header) {
  margin-bottom: 16px;
}

.mt16 {
  margin-top: 16px;
}

.resubmit-alert {
  margin-top: 16px;
}

.return-opinion-table {
  margin-top: 12px;
}

.opinion-card {
  margin-top: 0;
}

.form-actions {
  margin-top: 16px;
  text-align: right;
}

@media (max-width: 1199px) {
  .opinion-card {
    margin-top: 16px;
  }
}
</style>
