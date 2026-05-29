<template>
  <div class="page">
    <el-card>
      <div class="top-bar">
        <h2>AI 老师</h2>
        <div>
          <el-button @click="loadHistory">刷新历史</el-button>
          <el-button @click="goHome">返回首页</el-button>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-form label-width="100px">
        <el-form-item label="题目ID">
          <el-input
              v-model="form.questionId"
              placeholder="可选，不填就是普通聊天"
          />
        </el-form-item>

        <el-form-item label="问题">
          <el-input
              v-model="form.message"
              type="textarea"
              :rows="4"
              placeholder="请输入你想问 AI 老师的问题"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="sendMessage">
            发送
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="reply" style="margin-top: 20px">
      <h3>AI 回复</h3>
      <div class="reply">{{ reply }}</div>
    </el-card>

    <el-card style="margin-top: 20px">
      <h3>聊天历史</h3>

      <el-timeline>
        <el-timeline-item
            v-for="item in history"
            :key="item.id"
            :timestamp="item.createdTime"
        >
          <p><strong>我：</strong>{{ item.userMessage }}</p>
          <div class="reply">
            <strong>AI：</strong>{{ item.aiReply }}
          </div>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'

const router = useRouter()

const form = reactive({
  questionId: '',
  message: ''
})

const reply = ref('')
const history = ref([])
const loading = ref(false)

const sendMessage = async () => {
  if (!form.message) {
    ElMessage.warning('请输入问题')
    return
  }

  loading.value = true

  try {
    const body = {
      message: form.message
    }

    if (form.questionId) {
      body.questionId = Number(form.questionId)
    }

    const res = await request.post('/ai/chat', body)

    if (res.code === 200) {
      reply.value = res.data.reply
      ElMessage.success('AI已回复')
      form.message = ''
      loadHistory()
    } else {
      ElMessage.error(res.message || 'AI请求失败')
    }
  } finally {
    loading.value = false
  }
}

const loadHistory = async () => {
  const res = await request.get('/ai/chat/list')

  if (res.code === 200) {
    history.value = res.data || []
  }
}

const goHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadHistory()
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

.reply {
  padding: 12px;
  background: #f6f7f9;
  border-radius: 6px;
  white-space: pre-wrap;
  line-height: 1.8;
}
</style>