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
        <el-button type="primary" icon="Plus" @click="openMaterialForm" v-hasPermi="['DigitProj-ConsUnit:document:upload']">
          新增材料
        </el-button>
      </div>
      <el-table v-loading="materialLoading" :data="materialList">
        <el-table-column label="材料类型" prop="materialType" width="120" show-overflow-tooltip />
        <el-table-column label="材料名称" prop="materialName" min-width="160" show-overflow-tooltip />
        <el-table-column label="文件名" prop="fileName" min-width="160" show-overflow-tooltip />
        <el-table-column label="版本" prop="versionNo" width="70" align="center" />
        <el-table-column label="上传时间" prop="uploadedTime" width="160">
          <template #default="scope">{{ parseTime(scope.row.uploadedTime, '{y}-{m}-{d} {h}:{i}') }}</template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <el-dialog v-model="materialFormOpen" title="新增材料元数据" width="560px" append-to-body>
      <el-form ref="materialRef" :model="materialForm" :rules="materialRules" label-width="96px">
        <el-form-item label="材料类型" prop="materialType">
          <el-input v-model="materialForm.materialType" placeholder="如 可研报告、初设文件" maxlength="60" />
        </el-form-item>
        <el-form-item label="材料名称" prop="materialName">
          <el-input v-model="materialForm.materialName" placeholder="请输入材料名称" maxlength="120" />
        </el-form-item>
        <el-form-item label="文件名" prop="fileName">
          <el-input v-model="materialForm.fileName" placeholder="请输入文件名" maxlength="180" />
        </el-form-item>
        <el-form-item label="文件地址" prop="fileUrl">
          <el-input v-model="materialForm.fileUrl" placeholder="请输入文件地址或对象存储 key" maxlength="500" />
        </el-form-item>
        <el-form-item label="文件大小">
          <el-input-number v-model="materialForm.fileSize" :min="0" :step="1024" controls-position="right" style="width: 180px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="materialFormOpen = false">取消</el-button>
        <el-button type="primary" :loading="materialSaving" @click="submitMaterial">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ConstructionMyProject">
import { getConstructionProject, listConstructionProjects, submitConstructionProject } from '@/api/approval/construction'
import { addProjectMaterial, listProjectMaterials } from '@/api/approval/material'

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
const materialSaving = ref(false)
const materialFormOpen = ref(false)
const materialProject = ref({})
const materialList = ref([])
const materialRef = ref()
const materialForm = reactive({
  materialType: '',
  materialName: '',
  fileName: '',
  fileUrl: '',
  fileSize: 0
})

const materialRules = {
  materialType: [{ required: true, message: '材料类型不能为空', trigger: 'blur' }],
  materialName: [{ required: true, message: '材料名称不能为空', trigger: 'blur' }],
  fileName: [{ required: true, message: '文件名不能为空', trigger: 'blur' }],
  fileUrl: [{ required: true, message: '文件地址不能为空', trigger: 'blur' }]
}

const materialTitle = computed(() => {
  return materialProject.value.projectName ? '项目材料 - ' + materialProject.value.projectName : '项目材料'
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
    DESIGN: '初设评审',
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

function resetMaterialForm() {
  Object.assign(materialForm, {
    materialType: '',
    materialName: '',
    fileName: '',
    fileUrl: '',
    fileSize: 0
  })
  nextTick(() => materialRef.value?.clearValidate())
}

function openMaterialForm() {
  resetMaterialForm()
  materialFormOpen.value = true
}

function submitMaterial() {
  materialRef.value.validate(async valid => {
    if (!valid) {
      return
    }
    materialSaving.value = true
    try {
      await addProjectMaterial(materialProject.value.projectId, materialForm)
      proxy.$modal.msgSuccess('材料元数据保存成功')
      materialFormOpen.value = false
      await loadMaterials(materialProject.value.projectId)
      getList()
    } finally {
      materialSaving.value = false
    }
  })
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.drawer-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}
</style>
