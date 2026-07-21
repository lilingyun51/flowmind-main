<template>
  <div class="app-container construction-apply">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <span>项目申报</span>
          <el-tag :type="projectId ? 'warning' : 'info'">{{ projectId ? '退回编辑' : '草稿保存' }}</el-tag>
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
          title="草稿或退回项目可继续修改；点击提交申报后将进入 Flowable 流程并生成主管待办。"
          type="info"
          :closable="false"
          show-icon
          class="draft-alert"
        />

        <div class="form-actions">
          <el-button icon="DocumentChecked" :loading="saving" @click="handleSave">保存草稿</el-button>
          <el-button type="primary" icon="Promotion" :loading="submitting" @click="handleSubmit" v-hasPermi="['DigitProj-ConsUnit:apply:submit']">
            提交申报
          </el-button>
          <el-button icon="Refresh" @click="resetForm">重置</el-button>
          <el-button icon="FolderOpened" @click="goMyProject">我的项目库</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="ConstructionApply">
import { addConstructionProject, getConstructionProject, submitConstructionProject, updateConstructionProject } from '@/api/approval/construction'

const router = useRouter()
const route = useRoute()
const { proxy } = getCurrentInstance()

const projectRef = ref()
const saving = ref(false)
const submitting = ref(false)
const projectId = ref(undefined)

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
      const res = projectId.value
        ? await updateConstructionProject(projectId.value, form)
        : await addConstructionProject(form)
      proxy.$modal.msgSuccess('草稿保存成功')
      const savedProjectId = res.data && res.data.projectId
      if (!projectId.value && savedProjectId) {
        router.push('/traffic-project/approval/construction/myproject')
      }
    } finally {
      saving.value = false
    }
  })
}

function handleSubmit() {
  projectRef.value.validate(async valid => {
    if (!valid) {
      return
    }
    submitting.value = true
    try {
      let submitProjectId = projectId.value
      if (submitProjectId) {
        await updateConstructionProject(submitProjectId, form)
      } else {
        const res = await addConstructionProject(form)
        submitProjectId = res.data && res.data.projectId
      }
      if (!submitProjectId) {
        proxy.$modal.msgError('未获取到项目ID，不能提交')
        return
      }
      await submitConstructionProject(submitProjectId, { comment: '提交申报' })
      proxy.$modal.msgSuccess('项目已提交')
      router.push('/traffic-project/approval/construction/myproject')
    } finally {
      submitting.value = false
    }
  })
}

async function loadProject() {
  const routeProjectId = route.query.projectId
  if (!routeProjectId) {
    return
  }
  projectId.value = Number(routeProjectId)
  const res = await getConstructionProject(projectId.value)
  Object.assign(form, {
    projectName: res.data?.projectName || '',
    projectType: res.data?.projectType || '',
    constructionUnitName: res.data?.constructionUnitName || '',
    remark: res.data?.remark || ''
  })
}

onMounted(() => {
  loadProject()
})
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
