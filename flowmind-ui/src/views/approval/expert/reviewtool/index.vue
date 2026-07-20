<template>
  <div class="app-container expert-review-tool">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>评审意见模板</span>
          </template>
          <el-empty description="暂无模板" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>材料核查清单</span>
          </template>
          <el-checkbox-group v-model="checkItems">
            <el-checkbox label="项目基础信息完整" />
            <el-checkbox label="申报材料齐全" />
            <el-checkbox label="关键指标和建设内容一致" />
            <el-checkbox label="风险和整改建议已记录" />
          </el-checkbox-group>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>常用结论</span>
          </template>
          <el-space wrap>
            <el-tag>通过</el-tag>
            <el-tag type="warning">退回修改</el-tag>
            <el-tag type="info">补充材料</el-tag>
          </el-space>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="mt16">
      <template #header>
        <span>评审意见草稿</span>
      </template>
      <el-form label-width="96px">
        <el-form-item label="评审阶段">
          <el-select v-model="draft.stage" placeholder="请选择评审阶段" style="width: 220px">
            <el-option label="可研评审" value="FEASIBILITY_REVIEW" />
            <el-option label="初设评审" value="DESIGN_REVIEW" />
          </el-select>
        </el-form-item>
        <el-form-item label="意见内容">
          <el-input
            v-model="draft.content"
            type="textarea"
            :rows="6"
            maxlength="1000"
            show-word-limit
            placeholder="可先在这里整理专家评审意见"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" disabled>保存草稿</el-button>
          <el-button @click="resetDraft">清空</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="ApprovalExpertReviewTool">
const checkItems = ref([])
const draft = reactive({
  stage: undefined,
  content: ''
})

function resetDraft() {
  draft.stage = undefined
  draft.content = ''
  checkItems.value = []
}
</script>

<style scoped>
.mt16 {
  margin-top: 16px;
}

.expert-review-tool :deep(.el-checkbox) {
  display: block;
  height: 28px;
}
</style>
