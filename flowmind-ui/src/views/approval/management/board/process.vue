<template>
  <div class="app-container project-process-page">
    <div class="page-header">
      <div class="title-wrap">
        <el-button link icon="ArrowLeft" @click="goBack">返回</el-button>
        <el-divider direction="vertical" />
        <span class="page-title">项目流转记录</span>
        <span v-if="projectName" class="project-name">{{ projectName }}</span>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="process-tabs">
      <el-tab-pane label="流转记录" name="record">
        <el-card shadow="never" v-loading="loading">
          <el-empty v-if="!loading && historyProcNodeList.length === 0" description="暂无流转记录" />
          <el-timeline v-else class="process-timeline">
            <el-timeline-item
              v-for="(item, index) in historyProcNodeList"
              :key="index"
              :type="tagType(item.endTime)"
            >
              <p class="node-title">{{ item.activityName || '-' }}</p>
              <el-card v-if="item.activityType === 'startEvent'" class="node-card" shadow="hover">
                {{ item.assigneeName || '-' }} 在 {{ item.createTime || '-' }} 发起流程
              </el-card>
              <el-card v-else-if="item.activityType === 'userTask'" class="node-card" shadow="hover">
                <el-descriptions :column="5" :label-style="{ fontWeight: 'bold' }">
                  <el-descriptions-item label="实际办理">{{ item.assigneeName || '-' }}</el-descriptions-item>
                  <el-descriptions-item label="候选办理">{{ item.candidate || '-' }}</el-descriptions-item>
                  <el-descriptions-item label="接收时间">{{ item.createTime || '-' }}</el-descriptions-item>
                  <el-descriptions-item label="办结时间">{{ item.endTime || '-' }}</el-descriptions-item>
                  <el-descriptions-item label="耗时">{{ item.duration || '-' }}</el-descriptions-item>
                </el-descriptions>
                <div v-if="item.commentList && item.commentList.length > 0">
                  <div v-for="(comment, commentIndex) in item.commentList" :key="commentIndex">
                    <el-divider content-position="left">
                      <el-tag :type="approveTypeTag(comment.type)">{{ commentType(comment.type) }}</el-tag>
                      <el-tag type="info" effect="plain">{{ parseTime(comment.time, '{y}-{m}-{d} {h}:{i}:{s}') }}</el-tag>
                    </el-divider>
                    <span>{{ comment.fullMessage }}</span>
                  </div>
                </div>
              </el-card>
              <el-card v-else-if="item.activityType === 'endEvent'" class="node-card" shadow="hover">
                {{ item.createTime || '-' }} 结束流程
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="流程跟踪" name="track">
        <el-card shadow="never" v-loading="loading">
          <ProcessViewer
            :key="`project-process-${loadIndex}`"
            :style="'height:' + height"
            :xml="processXml"
            :finishedInfo="finishedInfo"
            :allCommentList="historyProcNodeList"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup name="ApprovalManagementBoardProcess">
import { getCurrentInstance, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ProcessViewer from '@/components/ProcessViewer'
import { detailProcess } from '@/api/workflow/work/process'
import { parseTime } from '@/utils/ruoyi'

const route = useRoute()
const router = useRouter()
const { proxy } = getCurrentInstance()

const loading = ref(false)
const activeTab = ref('record')
const processXml = ref('')
const historyProcNodeList = ref([])
const finishedInfo = ref({})
const loadIndex = ref(0)
const height = ref(document.documentElement.clientHeight - 210 + 'px;')
const projectName = ref(route.query?.projectName || '')

const tagType = (val) => {
  return val ? 'success' : 'info'
}

const commentType = (val) => {
  switch (val) {
    case '1': return '通过'
    case '2': return '退回'
    case '3': return '驳回'
    case '4': return '委派'
    case '5': return '转办'
    case '6': return '终止'
    case '7': return '撤回'
    default: return val || '-'
  }
}

const approveTypeTag = (val) => {
  switch (val) {
    case '1': return 'success'
    case '2': return 'warning'
    case '3': return 'danger'
    case '4': return 'primary'
    case '5': return 'success'
    case '6': return 'danger'
    case '7': return 'info'
    default: return 'info'
  }
}

const getProcessDetails = async () => {
  const procInsId = route.params?.procInsId
  if (!procInsId) {
    proxy.$modal.msgWarning('该项目暂无流程流转记录')
    return
  }

  loading.value = true
  try {
    const res = await detailProcess({
      procInsId,
      taskId: route.query?.taskId
    })
    const data = res.data || {}
    processXml.value = data.bpmnXml || ''
    historyProcNodeList.value = data.historyProcNodeList || []
    finishedInfo.value = data.flowViewer || {}
    loadIndex.value++
  } catch (error) {
    proxy.$modal.msgError('获取项目流转记录失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/traffic-project/approval/approval/board')
}

onMounted(() => {
  getProcessDetails()
})
</script>

<style scoped>
.project-process-page {
  background: #f6f8fb;
  min-height: calc(100vh - 84px);
}

.page-header {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 16px;
  padding: 14px 16px;
}

.title-wrap {
  display: flex;
  align-items: center;
  min-width: 0;
}

.page-title {
  color: #1f2d3d;
  font-size: 18px;
  font-weight: 600;
}

.project-name {
  color: #606266;
  margin-left: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.process-tabs {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 0 16px 16px;
}

.process-timeline {
  margin: 12px auto 0;
  max-width: 980px;
}

.node-title {
  font-weight: 700;
  margin: 0 0 8px;
}

.node-card {
  margin-bottom: 12px;
}
</style>
