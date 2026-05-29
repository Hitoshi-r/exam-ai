<template>
  <div class="page">
    <el-card>
      <div class="top-bar">
        <h2>我的错题本</h2>
        <div>
          <el-button type="primary" @click="loadWrongList">刷新</el-button>
          <el-button @click="goHome">返回首页</el-button>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-table :data="wrongList" border style="width: 100%">
        <el-table-column prop="wrongId" label="错题ID" width="100" />
        <el-table-column prop="questionId" label="题目ID" width="100" />

        <el-table-column prop="questionText" label="题目" min-width="320">
          <template #default="scope">
            <div class="question-text">{{ scope.row.questionText }}</div>
          </template>
        </el-table-column>

        <el-table-column prop="userAnswer" label="我的答案" width="100" />
        <el-table-column prop="correctAnswer" label="正确答案" width="100" />

        <el-table-column label="操作" width="220">
          <template #default="scope">
            <el-button size="small" type="primary" @click="showDetail(scope.row)">
              查看解析
            </el-button>

            <el-button size="small" type="success" @click="aiReason(scope.row)">
              AI分析
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="错题详情" width="700px">
      <div v-if="current">
        <h3>{{ current.questionText }}</h3>

        <p><strong>选项：</strong></p>
        <pre>{{ current.options }}</pre>

        <p><strong>我的答案：</strong>{{ current.userAnswer }}</p>
        <p><strong>正确答案：</strong>{{ current.correctAnswer }}</p>

        <p><strong>解析：</strong></p>
        <div class="analysis">{{ current.analysis || '暂无解析' }}</div>

        <p><strong>AI建议：</strong></p>
        <div class="analysis">{{ current.recommendation || '暂无AI建议' }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'

const router = useRouter()
const wrongList = ref([])
const dialogVisible = ref(false)
const current = ref(null)

const loadWrongList = async () => {
  const res = await request.get('/wrong/list/detail')

  if (res.code === 200) {
    wrongList.value = res.data || []
  } else {
    ElMessage.error(res.message || '加载错题失败')
  }
}

const showDetail = row => {
  current.value = row
  dialogVisible.value = true
}

const aiReason = async row => {
  const wrongId = row.wrongId || row.id

  if (!wrongId) {
    ElMessage.error('错题ID不存在')
    return
  }

  const res = await request.post(`/wrong/ai-reason/${wrongId}`)

  if (res.code === 200) {
    ElMessage.success('AI分析完成')
    row.recommendation = res.data
    current.value = row
    dialogVisible.value = true
  } else {
    ElMessage.error(res.message || 'AI分析失败')
  }
}

const goHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadWrongList()
})
</script>

<style scoped>
.page {
  padding: 30px;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-text {
  white-space: normal;
  word-break: break-all;
  line-height: 1.6;
}

.analysis {
  padding: 12px;
  background: #f6f7f9;
  border-radius: 6px;
  white-space: pre-wrap;
  line-height: 1.8;
}
</style>