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
      <el-form-item label="提醒类型" prop="noticeType">
        <el-select v-model="queryParams.noticeType" placeholder="请选择" clearable style="width: 180px">
          <el-option label="退回提醒" value="RETURN" />
          <el-option label="补正提醒" value="CORRECTION" />
          <el-option label="批准提醒" value="APPROVED" />
          <el-option label="暂停提醒" value="SUSPENDED" />
          <el-option label="终止提醒" value="TERMINATED" />
        </el-select>
      </el-form-item>
      <el-form-item label="阅读状态" prop="readStatus">
        <el-select v-model="queryParams.readStatus" placeholder="请选择" clearable style="width: 140px">
          <el-option label="未读" value="0" />
          <el-option label="已读" value="1" />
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
            <el-button plain icon="Refresh" @click="getList">刷新</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
        </el-row>
      </template>

      <el-table v-loading="loading" :data="noticeList">
        <el-table-column label="状态" align="center" prop="readStatus" width="90">
          <template #default="scope">
            <el-tag :type="scope.row.readStatus === '1' ? 'info' : 'danger'">
              {{ scope.row.readStatus === '1' ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提醒类型" align="center" prop="noticeType" width="120">
          <template #default="scope">
            <el-tag :type="noticeTypeTag(scope.row.noticeType)">{{ noticeTypeLabel(scope.row.noticeType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提醒标题" prop="noticeTitle" min-width="180" show-overflow-tooltip />
        <el-table-column label="项目名称" prop="projectName" min-width="180" show-overflow-tooltip />
        <el-table-column label="提醒内容" prop="noticeContent" min-width="260" show-overflow-tooltip />
        <el-table-column label="提醒时间" align="center" prop="createTime" width="170">
          <template #default="scope">{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</template>
        </el-table-column>
        <el-table-column label="阅读时间" align="center" prop="readTime" width="170">
          <template #default="scope">{{ scope.row.readTime ? parseTime(scope.row.readTime, '{y}-{m}-{d} {h}:{i}') : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="120" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.readStatus !== '1'"
              link
              type="primary"
              icon="Check"
              @click="markRead(scope.row)"
              v-hasPermi="['DigitProj-ConsUnit:notice:read']"
            >
              标记已读
            </el-button>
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

<script setup name="ApprovalConstructionNotice">
import { listConstructionNotices, readConstructionNotice } from '@/api/approval/construction'

const { proxy } = getCurrentInstance()

const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const noticeList = ref([])
const queryRef = ref()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectName: '',
  noticeType: '',
  readStatus: ''
})

function noticeTypeLabel(type) {
  const map = {
    RETURN: '退回提醒',
    CORRECTION: '补正提醒',
    APPROVED: '批准提醒',
    SUSPENDED: '暂停提醒',
    TERMINATED: '终止提醒'
  }
  return map[type] || type || '-'
}

function noticeTypeTag(type) {
  const map = {
    RETURN: 'danger',
    CORRECTION: 'warning',
    APPROVED: 'success',
    SUSPENDED: 'warning',
    TERMINATED: 'danger'
  }
  return map[type] || ''
}

async function getList() {
  loading.value = true
  try {
    const res = await listConstructionNotices(queryParams)
    noticeList.value = res.rows || []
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

async function markRead(row) {
  await readConstructionNotice(row.noticeId)
  proxy.$modal.msgSuccess('已标记为已读')
  getList()
}

onMounted(() => {
  getList()
})
</script>
