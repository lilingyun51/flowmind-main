<template>
  <div class="app-container expert-review-detail">
    <el-page-header content="评审任务详情" @back="goBack" />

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
              <el-tag type="warning">{{ formatStage(detail.stage) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="任务名称">{{ detail.taskName || '-' }}</el-descriptions-item>
          </el-descriptions>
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

const route = useRoute()
const router = useRouter()
const { proxy } = getCurrentInstance()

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

function formatStage(stage) {
  const stageMap = {
    FEASIBILITY: '可研评审',
    FEASIBILITY_REVIEW: '可研评审',
    DESIGN: '初设评审',
    DESIGN_REVIEW: '初设评审'
  }
  return stageMap[stage] || stage || '-'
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
      router.push('/approval/expert/reviewtodo')
    }).finally(() => {
      submitting.value = false
    })
  })
}

function goBack() {
  router.back()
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
