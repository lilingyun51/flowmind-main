<template>
  <div class="app-container construction-apply">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <span>项目申报</span>
          <el-tag type="info">草稿保存</el-tag>
        </div>
      </template>

      <el-form ref="projectRef" :model="form" :rules="rules" label-width="120px" class="project-form">
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="项目名称" prop="projectName">
              <el-input v-model="form.projectName" placeholder="请输入项目名称" maxlength="120" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目类型" prop="projectType">
              <el-select v-model="form.projectType" placeholder="请选择项目类型" clearable style="width: 100%">
                <el-option label="信息化建设" value="INFO_SYSTEM" />
                <el-option label="基础设施" value="INFRASTRUCTURE" />
                <el-option label="软件服务" value="SOFTWARE_SERVICE" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="建设单位" prop="constructionUnitName">
              <el-input v-model="form.constructionUnitName" placeholder="请输入建设单位名称" maxlength="80" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申报阶段">
              <el-input value="立项申报" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="申报说明" prop="remark">
              <el-input
                v-model="form.remark"
                type="textarea"
                :rows="6"
                maxlength="500"
                show-word-limit
                placeholder="请输入项目背景、建设内容或补充说明"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-alert
          title="当前提交动作只保存草稿，项目状态固定为 DRAFT，暂不强依赖 Flowable 流程实例。"
          type="info"
          :closable="false"
          show-icon
          class="draft-alert"
        />

        <div class="form-actions">
          <el-button type="primary" icon="DocumentChecked" :loading="saving" @click="handleSave">保存草稿</el-button>
          <el-button icon="Refresh" @click="resetForm">重置</el-button>
          <el-button icon="FolderOpened" @click="goMyProject">我的项目库</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="ConstructionApply">
import { addConstructionProject } from '@/api/approval/construction'

const router = useRouter()
const { proxy } = getCurrentInstance()

const projectRef = ref()
const saving = ref(false)

const form = reactive({
  projectName: '',
  projectType: '',
  constructionUnitName: '',
  remark: ''
})

const rules = {
  projectName: [{ required: true, message: '项目名称不能为空', trigger: 'blur' }],
  projectType: [{ required: true, message: '项目类型不能为空', trigger: 'change' }],
  constructionUnitName: [{ required: true, message: '建设单位不能为空', trigger: 'blur' }]
}

function resetForm() {
  projectRef.value?.resetFields()
}

function goMyProject() {
  router.push('/traffic-project/approval/construction/myproject')
}

function handleSave() {
  projectRef.value.validate(async valid => {
    if (!valid) {
      return
    }
    saving.value = true
    try {
      const res = await addConstructionProject(form)
      proxy.$modal.msgSuccess('草稿保存成功')
      const projectId = res.data && res.data.projectId
      if (projectId) {
        router.push('/traffic-project/approval/construction/myproject')
      }
    } finally {
      saving.value = false
    }
  })
}
</script>

<style scoped>
.construction-apply {
  max-width: 1180px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.project-form {
  max-width: 980px;
}

.draft-alert {
  margin: 4px 0 20px;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}
</style>
