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
      <el-form-item label="材料类型" prop="materialType">
        <el-select v-model="queryParams.materialType" placeholder="请选择" clearable filterable style="width: 180px">
          <el-option label="立项材料" value="PROPOSAL" />
          <el-option label="可研材料" value="FEASIBILITY" />
          <el-option label="初设材料" value="DESIGN" />
          <el-option label="补正材料" value="CORRECTION" />
        </el-select>
      </el-form-item>
      <el-form-item label="版本号" prop="versionNo">
        <el-input-number v-model="queryParams.versionNo" :min="1" controls-position="right" clearable style="width: 140px" />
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
            <el-button plain icon="Refresh" @click="getList">刷新</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
        </el-row>
      </template>

      <el-table v-loading="loading" :data="documentList">
        <el-table-column label="项目编号" prop="projectCode" min-width="150" show-overflow-tooltip />
        <el-table-column label="项目名称" prop="projectName" min-width="180" show-overflow-tooltip />
        <el-table-column label="项目状态" align="center" prop="projectStatus" width="120">
          <template #default="scope">
            <el-tag :type="statusType(scope.row.projectStatus)">{{ statusLabel(scope.row.projectStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="材料类型" align="center" prop="materialType" width="120">
          <template #default="scope">
            <el-tag>{{ materialTypeLabel(scope.row.materialType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="材料名称" prop="materialName" min-width="160" show-overflow-tooltip />
        <el-table-column label="文件名" prop="fileName" min-width="180" show-overflow-tooltip />
        <el-table-column label="版本" align="center" prop="versionNo" width="80" />
        <el-table-column label="所属阶段" align="center" prop="stage" width="110">
          <template #default="scope">{{ stageLabel(scope.row.stage) }}</template>
        </el-table-column>
        <el-table-column label="上传人" prop="uploadedBy" width="140" show-overflow-tooltip />
        <el-table-column label="上传时间" align="center" prop="uploadedTime" width="170">
          <template #default="scope">{{ parseTime(scope.row.uploadedTime, '{y}-{m}-{d} {h}:{i}') }}</template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="90" fixed="right">
          <template #default="scope">
            <el-tooltip content="打开文件" placement="top" v-if="scope.row.fileUrl">
              <el-button link type="primary" icon="Link" @click="openFile(scope.row)" />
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
  </div>
</template>

<script setup name="ApprovalConstructionDocument">
import { listConstructionDocuments } from '@/api/approval/construction'

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const documentList = ref([])
const queryRef = ref()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectName: '',
  materialType: '',
  versionNo: undefined
})

function materialTypeLabel(type) {
  const map = {
    APPLY: '立项材料',
    PROPOSAL: '立项材料',
    FEASIBILITY: '可研材料',
    DESIGN: '初设材料',
    CORRECTION: '补正材料'
  }
  return map[type] || type || '-'
}

function statusLabel(status) {
  const map = {
    DRAFT: '草稿',
    SUBMITTED: '已提交',
    FEASIBILITY_RETURNED: '可研退回',
    DESIGN_RETURNED: '初设退回',
    FEASIBILITY_REVIEW: '可研评审中',
    DESIGN_REVIEW: '初设评审中',
    APPROVED: '已批准',
    SUSPENDED: '已暂停',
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
    CORRECTION: '补正',
    DECISION: '最终决策'
  }
  return map[stage] || stage || '-'
}

async function getList() {
  loading.value = true
  try {
    const res = await listConstructionDocuments(queryParams)
    documentList.value = res.rows || []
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
  queryParams.versionNo = undefined
  handleQuery()
}

function openFile(row) {
  window.open(row.fileUrl, '_blank')
}

onMounted(() => {
  getList()
})
</script>
