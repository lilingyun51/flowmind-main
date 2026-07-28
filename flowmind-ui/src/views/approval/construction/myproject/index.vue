<template>
  <div class="app-container">
    <el-form v-show="showSearch" ref="queryRef" :model="queryParams" :inline="true" label-width="76px">
      <el-form-item label="项目名称" prop="projectName">
        <el-input
          v-model="queryParams.projectName"
          placeholder="请输入项目名称"
          clearable
          style="width: 220px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="项目状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 180px">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="已提交" value="SUBMITTED" />
          <el-option label="可研退回" value="FEASIBILITY_RETURNED" />
          <el-option label="初设退回" value="DESIGN_RETURNED" />
          <el-option label="审批中" value="IN_PROGRESS" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已暂缓" value="SUSPENDED" />
          <el-option label="已终止" value="TERMINATED" />
        </el-select>
      </el-form-item>
      <el-form-item label="申报阶段" prop="stage">
        <el-select v-model="queryParams.stage" placeholder="请选择" clearable style="width: 180px">
          <el-option label="立项申报" value="APPLY" />
          <el-option label="可研评审" value="FEASIBILITY" />
          <el-option label="初设评审" value="DESIGN" />
          <el-option label="最终决策" value="DECISION" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-card shadow="never">
      <template #header>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="goApply" v-hasPermi="['DigitProj-ConsUnit:apply:add']">
              新增申报
            </el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
        </el-row>
      </template>

      <el-table v-loading="loading" :data="projectList">
        <el-table-column label="项目编号" align="center" prop="projectCode" min-width="150" show-overflow-tooltip />
        <el-table-column label="项目名称" align="center" prop="projectName" min-width="180" show-overflow-tooltip />
        <el-table-column label="项目类型" align="center" prop="projectType" min-width="120" show-overflow-tooltip />
        <el-table-column label="状态" align="center" prop="status" width="100">
          <template #default="scope">
            <el-tag :type="statusType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="阶段" align="center" prop="stage" width="110">
          <template #default="scope">{{ stageLabel(scope.row.stage) }}</template>
        </el-table-column>
        <el-table-column label="材料数" align="center" prop="materialCount" width="90" />
        <el-table-column label="创建时间" align="center" prop="createTime" width="170">
          <template #default="scope">{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="编辑" placement="top" v-if="canEdit(scope.row)">
              <el-button link type="primary" icon="Edit" @click="editProject(scope.row)" v-hasPermi="['DigitProj-ConsUnit:apply:edit']" />
            </el-tooltip>
            <el-tooltip content="提交申报" placement="top" v-if="canSubmit(scope.row)">
              <el-button link type="success" icon="Promotion" :loading="submittingId === scope.row.projectId" @click="submitProject(scope.row)" v-hasPermi="['DigitProj-ConsUnit:apply:submit']" />
            </el-tooltip>
            <el-tooltip content="查看材料" placement="top">
              <el-button link type="primary" icon="FolderOpened" @click="openMaterials(scope.row)" />
            </el-tooltip>
            <el-tooltip content="查看详情" placement="top">
              <el-button link type="primary" icon="View" @click="openDetail(scope.row)" />
            </el-tooltip>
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

    <el-drawer v-model="detailOpen" title="项目详情" size="520px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="项目编号">{{ detail.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ detail.projectName }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ detail.projectType }}</el-descriptions-item>
        <el-descriptions-item label="建设单位">{{ detail.constructionUnitName }}</el-descriptions-item>
        <el-descriptions-item label="项目状态">{{ statusLabel(detail.status) }}</el-descriptions-item>
        <el-descriptions-item label="申报阶段">{{ stageLabel(detail.stage) }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <el-drawer v-model="materialOpen" :title="materialTitle" size="720px" @closed="closeMaterials">
      <div class="drawer-toolbar">
        <el-button v-if="materialEditable" type="primary" icon="Plus" @click="openMaterialForm" v-hasPermi="['DigitProj-ConsUnit:document:upload']">
          新增材料
        </el-button>
      </div>
      <el-table v-loading="materialLoading" :data="materialList">
        <el-table-column label="材料类型" prop="materialType" width="120" show-overflow-tooltip />
        <el-table-column label="材料名称" prop="materialName" min-width="160" show-overflow-tooltip />
        <el-table-column label="文件名" prop="fileName" min-width="180" show-overflow-tooltip>
          <template #default="scope">
            <el-link v-if="scope.row.fileUrl" :href="scope.row.fileUrl" target="_blank" type="primary" :underline="false">
              {{ scope.row.fileName || '查看文件' }}
            </el-link>
            <span v-else>{{ scope.row.fileName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="版本" prop="versionNo" width="70" align="center" />
        <el-table-column label="上传时间" prop="uploadedTime" width="160">
          <template #default="scope">{{ parseTime(scope.row.uploadedTime, '{y}-{m}-{d} {h}:{i}') }}</template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <el-dialog v-model="materialFormOpen" title="新增材料" width="520px" append-to-body @closed="resetMaterialDialog">
      <el-form label-width="96px">
        <el-form-item label="材料类型" required>
          <el-select v-model="selectedMaterialType" placeholder="请选择材料类型" style="width: 100%">
            <el-option
              v-for="item in materialTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="上传文件" required>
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
            <el-button type="primary" icon="Upload" :loading="materialUploading">
              选取文件
            </el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="materialFormOpen = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ConstructionMyProject">
import { getConstructionProject, listConstructionProjects, submitConstructionProject } from '@/api/approval/construction'
import { addProjectMaterial, listProjectMaterials } from '@/api/approval/material'
import { getToken } from '@/utils/auth'

const router = useRouter()
const { proxy } = getCurrentInstance()

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const projectList = ref([])
const queryRef = ref()
const submittingId = ref(undefined)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectName: '',
  status: '',
  stage: ''
})

const detailOpen = ref(false)
const detail = ref({})

const materialOpen = ref(false)
const materialLoading = ref(false)
const materialUploading = ref(false)
const materialFormOpen = ref(false)
const materialProject = ref({})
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

const materialTitle = computed(() => {
  return materialProject.value.projectName ? '项目材料 - ' + materialProject.value.projectName : '项目材料'
})

const materialEditable = computed(() => {
  return !!materialProject.value.projectId && canEdit(materialProject.value)
})

function statusLabel(status) {
  const map = {
    DRAFT: '草稿',
    SUBMITTED: '已提交',
    FEASIBILITY_RETURNED: '可研退回',
    DESIGN_RETURNED: '初设退回',
    FEASIBILITY_REVIEW: '可研评审中',
    DESIGN_REVIEW: '初设评审中',
    IN_PROGRESS: '审批中',
    APPROVED: '已通过',
    SUSPENDED: '已暂缓',
    TERMINATED: '已终止'
  }
  return map[status] || status || '-'
}

function statusType(status) {
  const map = {
    DRAFT: 'info',
    SUBMITTED: 'warning',
    FEASIBILITY_RETURNED: 'danger',
    DESIGN_RETURNED: 'danger',
    FEASIBILITY_REVIEW: 'warning',
    DESIGN_REVIEW: 'warning',
    IN_PROGRESS: 'warning',
    APPROVED: 'success',
    SUSPENDED: 'warning',
    TERMINATED: 'danger'
  }
  return map[status] || ''
}

function stageLabel(stage) {
  const map = {
    APPLY: '立项申报',
    FEASIBILITY: '可研评审',
    FEASIBILITY_SUMMARY_RETURN: '可研退回待补正',
    FEASIBILITY_CORRECTED: '可研补正',
    DESIGN: '初设评审',
    DESIGN_SUMMARY_RETURN: '初设退回待补正',
    DESIGN_CORRECTED: '初设补正',
    DECISION: '最终决策'
  }
  return map[stage] || stage || '-'
}

async function getList() {
  loading.value = true
  try {
    const res = await listConstructionProjects(queryParams)
    projectList.value = res.rows || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryRef.value?.resetFields()
  handleQuery()
}

function goApply() {
  router.push('/traffic-project/approval/construction/apply')
}

function canEdit(row) {
  return ['DRAFT', 'FEASIBILITY_RETURNED', 'DESIGN_RETURNED'].includes(row.status)
}

function canSubmit(row) {
  return canEdit(row)
}

function editProject(row) {
  router.push({
    path: '/traffic-project/approval/construction/apply',
    query: { projectId: row.projectId }
  })
}

async function submitProject(row) {
  await proxy.$modal.confirm('确认提交项目"' + row.projectName + '"吗？')
  submittingId.value = row.projectId
  try {
    await submitConstructionProject(row.projectId, { comment: '提交申报' })
    proxy.$modal.msgSuccess('项目已提交')
    getList()
  } finally {
    submittingId.value = undefined
  }
}

async function openDetail(row) {
  const res = await getConstructionProject(row.projectId)
  detail.value = res.data || {}
  detailOpen.value = true
}

async function openMaterials(row) {
  materialProject.value = row
  materialOpen.value = true
  await loadMaterials(row.projectId)
}

function closeMaterials() {
  materialProject.value = {}
  materialList.value = []
  pendingUploadFile.value = undefined
  selectedMaterialType.value = 'PROPOSAL'
  materialUploading.value = false
  materialFormOpen.value = false
}

async function loadMaterials(projectId) {
  materialLoading.value = true
  try {
    const res = await listProjectMaterials(projectId)
    materialList.value = res.data || []
  } finally {
    materialLoading.value = false
  }
}

function openMaterialForm() {
  if (!materialEditable.value) {
    proxy.$modal.msgError('当前项目状态不允许上传材料')
    return
  }
  resetMaterialDialog()
  materialFormOpen.value = true
}

function resetMaterialDialog() {
  pendingUploadFile.value = undefined
  selectedMaterialType.value = 'PROPOSAL'
  materialUploading.value = false
}

function beforeMaterialUpload(file) {
  if (!materialEditable.value) {
    proxy.$modal.msgError('当前项目状态不允许上传材料')
    return false
  }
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
  return true
}

async function handleMaterialUploadSuccess(res, file) {
  try {
    if (res.code !== 200) {
      proxy.$modal.msgError(res.msg || '上传文件失败')
      return
    }
    const uploadedFile = res.data || {}
    const rawFile = pendingUploadFile.value || file.raw || file
    const fileUrl = uploadedFile.url || res.url
    if (!fileUrl) {
      proxy.$modal.msgError('上传文件未返回文件地址')
      return
    }
    await addProjectMaterial(materialProject.value.projectId, {
      materialType: selectedMaterialType.value,
      materialName: materialTypeLabel(selectedMaterialType.value),
      fileName: rawFile.name || uploadedFile.originalFilename || uploadedFile.name || file.name,
      fileUrl,
      fileSize: rawFile.size || 0,
      stage: materialProject.value.stage || 'APPLY'
    })
    proxy.$modal.msgSuccess('材料上传成功')
    await loadMaterials(materialProject.value.projectId)
    await getList()
    materialFormOpen.value = false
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

function materialTypeLabel(type) {
  const option = materialTypeOptions.find(item => item.value === type)
  return option ? option.label : type || '-'
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.drawer-toolbar {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: 12px;
}
</style>
