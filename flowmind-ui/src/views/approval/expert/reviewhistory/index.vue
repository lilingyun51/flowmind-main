<template>
  <div class="app-container expert-review-history">
    <el-form v-show="showSearch" ref="queryRef" :model="queryParams" :inline="true">
      <el-form-item label="项目名称" prop="projectName">
        <el-input
          v-model="queryParams.projectName"
          placeholder="请输入项目名称"
          clearable
          style="width: 220px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="评审阶段" prop="stage">
        <el-select v-model="queryParams.stage" placeholder="请选择评审阶段" clearable style="width: 180px">
          <el-option label="可研评审" value="FEASIBILITY" />
          <el-option label="初设评审" value="DESIGN" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button plain icon="Refresh" @click="getList">刷新</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="historyList" empty-text="暂无历史办理">
      <el-table-column label="项目编号" prop="projectCode" width="160" show-overflow-tooltip />
      <el-table-column label="项目名称" prop="projectName" min-width="220" show-overflow-tooltip />
      <el-table-column label="建设单位" prop="constructionUnitName" min-width="180" show-overflow-tooltip />
      <el-table-column label="评审阶段" prop="stage" width="110">
        <template #default="scope">
          <el-tag>{{ formatStage(scope.row.stage) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="评审结论" prop="opinionResult" width="110">
        <template #default="scope">
          <el-tag :type="resultTagType(scope.row.opinionResult)">
            {{ formatResult(scope.row.opinionResult) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="项目状态" prop="status" width="130">
        <template #default="scope">
          <el-tag effect="plain" :type="statusTagType(scope.row.status)">
            {{ formatStatus(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" prop="submittedTime" width="170" />
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleDetail(scope.row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty
      v-if="!loading && historyList.length === 0"
      description="暂无历史办理"
      class="empty-state"
    />

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog v-model="detailOpen" title="历史办理详情" width="860px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目编号">{{ detail.projectCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ detail.projectName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ detail.projectType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="建设单位">{{ detail.constructionUnitName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="评审阶段">{{ formatStage(detail.stage) }}</el-descriptions-item>
        <el-descriptions-item label="项目状态">{{ formatStatus(detail.status) }}</el-descriptions-item>
        <el-descriptions-item label="评审结论">{{ formatResult(detail.opinionResult) }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ detail.submittedTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="本人意见" :span="2">
          {{ detail.opinionContent || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="项目最终意见" :span="2">
          {{ detail.approvalComment || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <el-table
        class="mt16"
        v-loading="detailLoading"
        :data="detail.materials || []"
        empty-text="暂无材料"
      >
        <el-table-column label="材料类型" prop="materialType" min-width="130" />
        <el-table-column label="材料名称" prop="materialName" min-width="220" show-overflow-tooltip />
        <el-table-column label="文件名" prop="fileName" min-width="180" show-overflow-tooltip />
        <el-table-column label="上传时间" prop="uploadedTime" width="170" />
        <el-table-column label="操作" width="100" align="center">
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
    </el-dialog>
  </div>
</template>

<script setup name="ApprovalExpertReviewHistory">
import { getExpertReviewHistoryDetail, listExpertReviewHistory } from '@/api/approval/expert'

const { proxy } = getCurrentInstance()

const loading = ref(false)
const detailLoading = ref(false)
const showSearch = ref(true)
const detailOpen = ref(false)
const historyList = ref([])
const detail = ref({})
const total = ref(0)

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    projectName: undefined,
    stage: undefined
  }
})

const { queryParams } = toRefs(data)

function formatStage(stage) {
  const stageMap = {
    FEASIBILITY: '可研评审',
    FEASIBILITY_REVIEW: '可研评审',
    DESIGN: '初设评审',
    DESIGN_REVIEW: '初设评审'
  }
  return stageMap[stage] || stage || '-'
}

function formatResult(result) {
  const resultMap = {
    PASS: '通过',
    RETURN: '退回修改'
  }
  return resultMap[result] || result || '-'
}

function formatStatus(status) {
  const statusMap = {
    DRAFT: '草稿',
    SUBMITTED: '已提交',
    FEASIBILITY_REVIEW: '可研评审中',
    DESIGN_REVIEW: '初设评审中',
    FEASIBILITY_RETURNED: '可研退回',
    DESIGN_RETURNED: '初设退回',
    APPROVED: '已立项',
    SUSPENDED: '暂缓',
    TERMINATED: '终止'
  }
  return statusMap[status] || status || '-'
}

function resultTagType(result) {
  return result === 'PASS' ? 'success' : result === 'RETURN' ? 'warning' : 'info'
}

function statusTagType(status) {
  if (status === 'APPROVED') {
    return 'success'
  }
  if (status === 'SUSPENDED' || status === 'TERMINATED') {
    return 'danger'
  }
  if (status === 'FEASIBILITY_RETURNED' || status === 'DESIGN_RETURNED') {
    return 'warning'
  }
  return 'info'
}

function getList() {
  loading.value = true
  listExpertReviewHistory(queryParams.value).then(response => {
    historyList.value = response.rows || []
    total.value = response.total || 0
  }).finally(() => {
    loading.value = false
  })
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm('queryRef')
  handleQuery()
}

function handleDetail(row) {
  if (!row.opinionId) {
    proxy.$modal.msgWarning('缺少意见编号')
    return
  }
  detailOpen.value = true
  detailLoading.value = true
  getExpertReviewHistoryDetail(row.opinionId).then(response => {
    detail.value = response.data || {}
  }).finally(() => {
    detailLoading.value = false
  })
}

function openMaterial(row) {
  if (row.fileUrl) {
    window.open(row.fileUrl, '_blank')
  }
}

getList()
</script>

<style scoped>
.empty-state {
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  margin-top: 16px;
}

.mt16 {
  margin-top: 16px;
}
</style>
