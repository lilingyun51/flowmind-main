<template>
  <div class="app-container expert-review-detail">
    <el-page-header content="评审任务详情" @back="goBack" />

    <el-row :gutter="16" class="mt16">
      <el-col :span="16">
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
            <span>材料区</span>
          </template>
          <el-table :data="detail.materials || []" empty-text="暂无材料">
            <el-table-column label="材料类型" prop="materialType" min-width="160" />
            <el-table-column label="材料名称" prop="materialName" min-width="220" show-overflow-tooltip />
            <el-table-column label="上传时间" prop="uploadedTime" width="180" />
            <el-table-column label="操作" width="120" align="center">
              <template #default>
                <el-button link type="primary" disabled>预览</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>意见区</span>
          </template>
          <el-form :model="opinionForm" label-position="top">
            <el-form-item label="评审结论">
              <el-radio-group v-model="opinionForm.result">
                <el-radio-button label="PASS">通过</el-radio-button>
                <el-radio-button label="RETURN">退回修改</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="评审意见">
              <el-input
                v-model="opinionForm.content"
                type="textarea"
                :rows="8"
                maxlength="1000"
                show-word-limit
                placeholder="请输入专家评审意见"
              />
            </el-form-item>
            <el-alert
              title="第一轮仅提供详情和意见区骨架，提交动作后续接入 Flowable 专家评审任务。"
              type="info"
              show-icon
              :closable="false"
            />
            <div class="form-actions">
              <el-button type="primary" disabled>提交意见</el-button>
              <el-button @click="goBack">返回</el-button>
            </div>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="ApprovalExpertReviewDetail">
import { getExpertReviewTaskDetail } from '@/api/approval/expert'

const route = useRoute()
const router = useRouter()
const { proxy } = getCurrentInstance()

const detail = ref({})
const opinionForm = reactive({
  result: 'PASS',
  content: ''
})

function formatStage(stage) {
  const stageMap = {
    FEASIBILITY_REVIEW: '可研评审',
    DESIGN_REVIEW: '初设评审'
  }
  return stageMap[stage] || stage || '-'
}

function getDetail() {
  const taskId = route.params.taskId || route.query.taskId
  if (!taskId) {
    proxy.$modal.msgWarning('缺少评审任务编号')
    return
  }
  getExpertReviewTaskDetail(taskId).then(response => {
    detail.value = response.data || {}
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

.form-actions {
  margin-top: 16px;
  text-align: right;
}
</style>
