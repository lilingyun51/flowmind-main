<template>
  <div class="app-container template-page">
    <el-form :model="queryParams" ref="queryRef" inline>
      <el-form-item label="模板名称" prop="templateName">
        <el-input
          v-model="queryParams.templateName"
          placeholder="请输入模板名称"
          clearable
          style="width: 220px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="模板类型" prop="templateType">
        <el-select v-model="queryParams.templateType" placeholder="请选择模板类型" clearable style="width: 180px">
          <el-option v-for="item in templateTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 140px">
          <el-option label="正常" value="0" />
          <el-option label="停用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['DigitProj-Management:template:add']">
          新增
        </el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="templateList" border>
      <el-table-column label="模板名称" prop="templateName" min-width="180" show-overflow-tooltip />
      <el-table-column label="模板类型" prop="templateType" width="170">
        <template #default="scope">
          {{ formatTemplateType(scope.row.templateType) }}
        </template>
      </el-table-column>
      <el-table-column label="版本" prop="versionNo" width="90" align="center" />
      <el-table-column label="状态" prop="status" width="100" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'info'">
            {{ scope.row.status === '0' ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" min-width="180" show-overflow-tooltip />
      <el-table-column label="创建人" prop="createBy" width="120" />
      <el-table-column label="创建时间" prop="createTime" width="180" />
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" v-model="open" width="640px" append-to-body>
      <el-form ref="templateRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="模板名称" prop="templateName">
          <el-input v-model="form.templateName" placeholder="请输入模板名称" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="模板类型" prop="templateType">
          <el-select v-model="form.templateType" placeholder="请选择模板类型" style="width: 100%">
            <el-option v-for="item in templateTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="版本号" prop="versionNo">
          <el-input-number v-model="form.versionNo" :min="1" :max="999" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="模板内容" prop="templateContent">
          <el-input
            v-model="form.templateContent"
            type="textarea"
            :rows="5"
            maxlength="2000"
            show-word-limit
            placeholder="请输入模板说明、材料清单或文本内容"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ApprovalManagementTemplate">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { addTemplate, listTemplates } from '@/api/approval/management/template'

const loading = ref(false)
const open = ref(false)
const title = ref('')
const total = ref(0)
const templateList = ref([])
const queryRef = ref()
const templateRef = ref()

const templateTypeOptions = [
  { label: '项目建议书', value: 'PROPOSAL' },
  { label: '可研报告', value: 'FEASIBILITY_REPORT' },
  { label: '初步设计方案', value: 'DESIGN_PLAN' },
  { label: '概算材料', value: 'BUDGET_ESTIMATE' },
  { label: '意见汇总表', value: 'REVIEW_SUMMARY' },
  { label: '最终方案', value: 'FINAL_PLAN' },
  { label: '批复文件', value: 'APPROVAL_DOCUMENT' },
  { label: '其他材料', value: 'OTHER' }
]

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  templateName: '',
  templateType: '',
  status: ''
})

const form = reactive({
  templateName: '',
  templateType: '',
  templateContent: '',
  versionNo: 1,
  status: '0',
  remark: ''
})

const rules = {
  templateName: [{ required: true, message: '模板名称不能为空', trigger: 'blur' }],
  templateType: [{ required: true, message: '模板类型不能为空', trigger: 'change' }]
}

function getList() {
  loading.value = true
  listTemplates(queryParams).then(response => {
    templateList.value = response.rows || []
    total.value = response.total || 0
  }).catch(() => {
    ElMessage.error('获取模板列表失败')
  }).finally(() => {
    loading.value = false
  })
}

function resetForm() {
  Object.assign(form, {
    templateName: '',
    templateType: '',
    templateContent: '',
    versionNo: 1,
    status: '0',
    remark: ''
  })
  templateRef.value?.clearValidate()
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryRef.value?.resetFields()
  handleQuery()
}

function handleAdd() {
  resetForm()
  open.value = true
  title.value = '新增模板'
}

function cancel() {
  open.value = false
  resetForm()
}

function submitForm() {
  templateRef.value.validate(valid => {
    if (!valid) {
      return
    }
    addTemplate(form).then(() => {
      ElMessage.success('新增模板成功')
      open.value = false
      getList()
    })
  })
}

function formatTemplateType(value) {
  const matched = templateTypeOptions.find(item => item.value === value)
  return matched ? matched.label : value || '-'
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.template-page {
  background: #f6f8fb;
  min-height: calc(100vh - 84px);
}
</style>
