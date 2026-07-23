<template>
  <div class="app-container approval-statistics">
    <el-row :gutter="16" class="summary-row">
      <el-col v-for="item in summaryCards" :key="item.key" :xs="12" :sm="8" :md="6" :lg="6" :xl="4">
        <el-card shadow="never" class="summary-card">
          <div class="summary-label">{{ item.label }}</div>
          <div class="summary-value">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="toolbar-card">
      <el-button type="primary" icon="Refresh" @click="loadStatistics">刷新统计</el-button>
      <el-button icon="Download" @click="exportCsv">导出统计</el-button>
    </el-card>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="12">
        <stat-table title="项目状态分布" :rows="displayStatusRows" />
      </el-col>
      <el-col :xs="24" :lg="12">
        <stat-table title="项目阶段分布" :rows="displayStageRows" />
      </el-col>
      <el-col :xs="24" :lg="12">
        <stat-table title="建设单位分布" :rows="statistics.constructionUnitRows" />
      </el-col>
      <el-col :xs="24" :lg="12">
        <stat-table title="预警等级分布" :rows="displayWarningRows" />
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="ApprovalStatistics">
import { computed, defineComponent, h, onMounted, reactive } from 'vue'
import { ElCard, ElTable, ElTableColumn, ElMessage } from 'element-plus'
import { getManagementStatistics } from '@/api/approval/management/board'

const statistics = reactive({
  projectTotal: 0,
  approved: 0,
  suspended: 0,
  terminated: 0,
  returned: 0,
  statusRows: [],
  stageRows: [],
  constructionUnitRows: [],
  warningRows: []
})

const statusText = {
  DRAFT: '草稿',
  SUBMITTED: '待受理',
  FEASIBILITY_REVIEW: '可研评审中',
  FEASIBILITY_RETURNED: '可研退回',
  DESIGN_REVIEW: '初设评审中',
  DESIGN_RETURNED: '初设退回',
  APPROVED: '已立项',
  SUSPENDED: '暂停',
  TERMINATED: '终止',
  ARCHIVED: '已归档'
}

const stageText = {
  DRAFT: '草稿',
  APPLY: '立项申报',
  SUBMITTED: '已提交',
  ACCEPT_PASSED: '受理通过',
  ACCEPT_RETURNED: '受理退回',
  FEASIBILITY: '可研评审',
  FEASIBILITY_REVIEW: '可研评审中',
  FEASIBILITY_SUMMARY_PASS: '可研汇总通过',
  FEASIBILITY_SUMMARY_RETURN: '可研汇总退回',
  FEASIBILITY_CORRECTED: '可研补正',
  DESIGN: '初设评审',
  DESIGN_REVIEW: '初设评审中',
  DESIGN_SUMMARY_PASS: '初设汇总通过',
  DESIGN_SUMMARY_RETURN: '初设汇总退回',
  DESIGN_CORRECTED: '初设补正',
  FINAL_DECISION: '最终决策'
}

const warningText = {
  GREEN: '正常',
  YELLOW: '临期',
  RED: '超期'
}

const mapRows = (rows, dict) => (rows || []).map(row => ({
  name: dict[row.name] || row.name || '-',
  value: row.value || 0
}))

const displayStatusRows = computed(() => mapRows(statistics.statusRows, statusText))
const displayStageRows = computed(() => mapRows(statistics.stageRows, stageText))
const displayWarningRows = computed(() => mapRows(statistics.warningRows, warningText))

const summaryCards = computed(() => [
  { key: 'projectTotal', label: '项目总数', value: statistics.projectTotal },
  { key: 'approved', label: '已立项', value: statistics.approved },
  { key: 'returned', label: '已退回', value: statistics.returned },
  { key: 'suspended', label: '暂停', value: statistics.suspended },
  { key: 'terminated', label: '终止', value: statistics.terminated }
])

const loadStatistics = async () => {
  const res = await getManagementStatistics()
  Object.assign(statistics, {
    projectTotal: res.data?.projectTotal || 0,
    approved: res.data?.approved || 0,
    suspended: res.data?.suspended || 0,
    terminated: res.data?.terminated || 0,
    returned: res.data?.returned || 0,
    statusRows: res.data?.statusRows || [],
    stageRows: res.data?.stageRows || [],
    constructionUnitRows: res.data?.constructionUnitRows || [],
    warningRows: res.data?.warningRows || []
  })
}

const exportCsv = () => {
  const sections = [
    ['项目状态分布', displayStatusRows.value],
    ['项目阶段分布', displayStageRows.value],
    ['建设单位分布', statistics.constructionUnitRows],
    ['预警等级分布', displayWarningRows.value]
  ]
  const lines = ['分类,名称,数量']
  sections.forEach(([section, rows]) => {
    ;(rows || []).forEach(row => {
      lines.push(`${section},${row.name || '-'},${row.value || 0}`)
    })
  })
  const blob = new Blob([`\uFEFF${lines.join('\n')}`], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `项目立项统计_${Date.now()}.csv`
  link.click()
  URL.revokeObjectURL(link.href)
  ElMessage.success('统计数据已导出')
}

const StatTable = defineComponent({
  name: 'StatTable',
  props: {
    title: {
      type: String,
      required: true
    },
    rows: {
      type: Array,
      default: () => []
    }
  },
  setup(props) {
    return () => h(ElCard, { shadow: 'never', class: 'stat-card' }, {
      header: () => h('span', props.title),
      default: () => h(ElTable, { data: props.rows, border: true, emptyText: '暂无数据' }, () => [
        h(ElTableColumn, { prop: 'name', label: '名称', minWidth: 180, showOverflowTooltip: true }),
        h(ElTableColumn, { prop: 'value', label: '数量', width: 120, align: 'center' })
      ])
    })
  }
})

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.approval-statistics {
  background: #f6f8fb;
  min-height: calc(100vh - 84px);
}

.summary-row {
  margin-bottom: 16px;
}

.summary-card,
.toolbar-card,
.stat-card {
  margin-bottom: 16px;
}

.summary-label {
  color: #606266;
  font-size: 13px;
  line-height: 20px;
}

.summary-value {
  color: #1f2d3d;
  font-size: 28px;
  font-weight: 600;
  line-height: 38px;
  margin-top: 8px;
}
</style>
