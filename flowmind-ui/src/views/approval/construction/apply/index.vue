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
          <el-col :span="24">
            <el-form-item label="申报材料">
              <div class="material-upload">
                <div class="material-toolbar">
                  <el-select v-model="selectedMaterialType" placeholder="请选择材料类型" style="width: 220px">
                    <el-option
                      v-for="item in materialTypeOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                  <el-upload
                    :action="uploadFileUrl"
                    :headers="uploadHeaders"
                    :before-upload="beforeMaterialUpload"
                    :on-success="handleMaterialUploadSuccess"
                    :on-error="handleMaterialUploadError"
                    :show-file-list="false"
                    :disabled="materialUploading"
                    accept=".doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.pdf"
                  >
                    <el-button type="primary" icon="Upload" :loading="materialUploading" v-hasPermi="['DigitProj-ConsUnit:document:upload']">
                      选取文件
                    </el-button>
                  </el-upload>
                </div>
                <div class="material-tip">
                  提交申报前至少上传一份项目建议书或可研报告，文件将随当前项目归档到资料中心。
                </div>
                <el-table :data="materialList" border empty-text="暂无申报材料" class="material-table">
                  <el-table-column label="材料类型" prop="materialType" width="150">
                    <template #default="scope">{{ materialTypeLabel(scope.row.materialType) }}</template>
                  </el-table-column>
                  <el-table-column label="材料名称" prop="materialName" min-width="160" show-overflow-tooltip />
                  <el-table-column label="文件名" prop="fileName" min-width="220" show-overflow-tooltip>
                    <template #default="scope">
                      <el-link v-if="scope.row.fileUrl" :href="scope.row.fileUrl" target="_blank" type="primary" :underline="false">
                        {{ scope.row.fileName || '查看文件' }}
                      </el-link>
                      <span v-else>{{ scope.row.fileName || '-' }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="大小" prop="fileSize" width="100">
                    <template #default="scope">{{ formatFileSize(scope.row.fileSize) }}</template>
                  </el-table-column>
                  <el-table-column label="上传时间" prop="uploadedTime" width="160">
                    <template #default="scope">{{ parseTime(scope.row.uploadedTime, '{y}-{m}-{d} {h}:{i}') }}</template>
                  </el-table-column>
                </el-table>
              </div>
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
import { addProjectMaterial, listProjectMaterials } from '@/api/approval/material'
import { getToken } from '@/utils/auth'

const router = useRouter()
const route = useRoute()
const { proxy } = getCurrentInstance()

const projectRef = ref()
const saving = ref(false)
const submitting = ref(false)
const projectId = ref(undefined)
const materialUploading = ref(false)
const materialList = ref([])
const pendingUploadFile = ref()
const selectedMaterialType = ref('PROPOSAL')
const uploadFileUrl = ref(import.meta.env.VITE_APP_BASE_API + '/file/upload')
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + getToken() }))

const materialTypeOptions = [
  { label: '项目建议书', value: 'PROPOSAL' },
  { label: '可研报告', value: 'FEASIBILITY_REPORT' },
  { label: '实施方案', value: 'DESIGN_PLAN' },
  { label: '其他', value: 'OTHER' }
]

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
  materialList.value = []
  selectedMaterialType.value = 'PROPOSAL'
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
        if (submitProjectId) {
          setCurrentProjectId(submitProjectId)
        }
      }
      if (!submitProjectId) {
        proxy.$modal.msgError('未获取到项目ID，不能提交')
        return
      }
      if (!hasRequiredMaterial()) {
        await loadMaterials(submitProjectId)
      }
      if (!hasRequiredMaterial()) {
        proxy.$modal.msgError('提交申报前请至少上传项目建议书或可研报告')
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

async function ensureProjectForUpload() {
  try {
    await projectRef.value.validate()
  } catch (error) {
    proxy.$modal.msgError('请先填写项目名称、项目类型和建设单位')
    return false
  }
  if (projectId.value) {
    return true
  }
  saving.value = true
  try {
    const res = await addConstructionProject(form)
    const savedProjectId = res.data && res.data.projectId
    if (!savedProjectId) {
      proxy.$modal.msgError('草稿保存失败，未获取到项目ID')
      return false
    }
    setCurrentProjectId(savedProjectId)
    proxy.$modal.msgSuccess('已自动保存草稿')
    return true
  } finally {
    saving.value = false
  }
}

async function beforeMaterialUpload(file) {
  if (!selectedMaterialType.value) {
    proxy.$modal.msgError('请先选择材料类型')
    return false
  }
  if (file.name.includes(',')) {
    proxy.$modal.msgError('文件名不能包含英文逗号')
    return false
  }
  pendingUploadFile.value = file
  materialUploading.value = true
  const ready = await ensureProjectForUpload()
  if (!ready) {
    materialUploading.value = false
  }
  return ready
}

async function handleMaterialUploadSuccess(res, file) {
  try {
    if (res.code !== 200) {
      proxy.$modal.msgError(res.msg || '上传文件失败')
      return
    }
    const uploadedFile = res.data || {}
    const rawFile = pendingUploadFile.value || file.raw || file
    await addProjectMaterial(projectId.value, {
      materialType: selectedMaterialType.value,
      materialName: materialTypeLabel(selectedMaterialType.value),
      fileName: rawFile.name || uploadedFile.name || file.name,
      fileUrl: uploadedFile.url,
      fileSize: rawFile.size || 0,
      stage: 'APPLY'
    })
    proxy.$modal.msgSuccess('申报材料上传成功')
    await loadMaterials(projectId.value)
  } finally {
    pendingUploadFile.value = undefined
    materialUploading.value = false
  }
}

function handleMaterialUploadError() {
  pendingUploadFile.value = undefined
  materialUploading.value = false
  proxy.$modal.msgError('上传文件失败')
}

async function loadMaterials(currentProjectId) {
  if (!currentProjectId) {
    materialList.value = []
    return
  }
  const res = await listProjectMaterials(currentProjectId)
  materialList.value = res.data || []
}

function hasRequiredMaterial() {
  return materialList.value.some(item => ['PROPOSAL', 'FEASIBILITY_REPORT'].includes(item.materialType))
}

function materialTypeLabel(type) {
  const option = materialTypeOptions.find(item => item.value === type)
  return option ? option.label : type || '-'
}

function formatFileSize(size) {
  const value = Number(size || 0)
  if (value <= 0) {
    return '-'
  }
  if (value < 1024 * 1024) {
    return Math.ceil(value / 1024) + ' KB'
  }
  return (value / 1024 / 1024).toFixed(1) + ' MB'
}

function setCurrentProjectId(currentProjectId) {
  projectId.value = Number(currentProjectId)
  router.replace({
    path: route.path,
    query: { ...route.query, projectId: currentProjectId }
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
  await loadMaterials(projectId.value)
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

.material-upload {
  width: 100%;
}

.material-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.material-tip {
  color: #909399;
  font-size: 13px;
  line-height: 22px;
  margin-bottom: 10px;
}

.material-table {
  width: 100%;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}
</style>
