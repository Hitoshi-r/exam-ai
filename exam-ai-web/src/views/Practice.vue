<template>
  <div class="practice-page">
    <el-card>
      <div class="top-bar">
        <h2>练题模式</h2>

        <div>
          <el-button @click="goHome">返回首页</el-button>
          <el-button type="primary" @click="loadQuestions">重新加载题目</el-button>
        </div>
      </div>
    </el-card>

    <el-card v-if="questions.length === 0" style="margin-top: 20px">
      <el-empty description="暂无题目">
        <el-button type="primary" @click="loadQuestions">加载题目</el-button>
      </el-empty>
    </el-card>

    <el-card v-else style="margin-top: 20px">
      <div class="question-header">
        <span>第 {{ currentIndex + 1 }} / {{ questions.length }} 题</span>
        <span>科目：{{ currentQuestion.subject || '未分类' }}</span>
      </div>

      <h3 class="question-title">
        {{ currentQuestion.questionText }}
      </h3>

      <div class="options">
        <el-radio-group v-model="userAnswer">
          <el-radio
              v-for="item in optionList"
              :key="item.value"
              :label="item.value"
              border
              class="option-item"
          >
            {{ item.text }}
          </el-radio>
        </el-radio-group>
      </div>

      <div class="actions">
        <el-button type="primary" @click="submitAnswer">
          提交答案
        </el-button>

        <el-button @click="prevQuestion" :disabled="currentIndex === 0">
          上一题
        </el-button>

        <el-button @click="nextQuestion" :disabled="currentIndex === questions.length - 1">
          下一题
        </el-button>
      </div>
    </el-card>

    <el-card v-if="submitResult" style="margin-top: 20px">
      <h3>答题结果</h3>

      <el-alert
          v-if="submitResult.correct"
          title="回答正确"
          type="success"
          show-icon
          :closable="false"
      />

      <el-alert
          v-else
          title="回答错误"
          type="error"
          show-icon
          :closable="false"
      />

      <div class="result-box">
        <p>
          <strong>你的答案：</strong>
          {{ userAnswer }}
        </p>

        <p>
          <strong>正确答案：</strong>
          {{ submitResult.correctAnswer }}
        </p>

        <p>
          <strong>解析：</strong>
        </p>

        <div class="analysis">
          {{ submitResult.analysis || '暂无解析' }}
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'

const router = useRouter()

const questions = ref([])
const currentIndex = ref(0)
const userAnswer = ref('')
const submitResult = ref(null)

const currentQuestion = computed(() => {
  return questions.value[currentIndex.value] || {}
})

const optionList = computed(() => {
  const options = currentQuestion.value.options

  if (!options) {
    return []
  }

  try {
    const arr = JSON.parse(options)

    return arr.map(item => {
      const text = String(item)
      const match = text.match(/^([A-Da-d])[\\.、．]/)

      return {
        value: match ? match[1].toUpperCase() : text.substring(0, 1).toUpperCase(),
        text
      }
    })
  } catch (e) {
    return options
        .split('\n')
        .filter(item => item.trim() !== '')
        .map(item => {
          const text = item.trim()
          const match = text.match(/^([A-Da-d])[\\.、．]/)

          return {
            value: match ? match[1].toUpperCase() : text.substring(0, 1).toUpperCase(),
            text
          }
        })
  }
})

const loadQuestions = async () => {
  try {
    const res = await request.get('/question/list')

    if (res.code === 200) {
      questions.value = res.data || []
      currentIndex.value = 0
      userAnswer.value = ''
      submitResult.value = null
      ElMessage.success('题目加载成功')
    } else {
      ElMessage.error(res.message || '题目加载失败')
    }
  } catch (e) {
    ElMessage.error('加载题目失败')
  }
}

const submitAnswer = async () => {
  if (!currentQuestion.value.id) {
    ElMessage.warning('当前没有题目')
    return
  }

  if (!userAnswer.value) {
    ElMessage.warning('请选择答案')
    return
  }

  try {
    const res = await request.post('/practice/submit', {
      questionId: currentQuestion.value.id,
      userAnswer: userAnswer.value,
      duration: 20
    })

    if (res.code === 200) {
      submitResult.value = res.data

      if (res.data.correct) {
        ElMessage.success('回答正确')
      } else {
        ElMessage.error('回答错误，已加入错题本')
      }
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } catch (e) {
    ElMessage.error('提交失败')
  }
}

const nextQuestion = () => {
  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
    userAnswer.value = ''
    submitResult.value = null
  }
}

const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
    userAnswer.value = ''
    submitResult.value = null
  }
}

const goHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadQuestions()
})
</script>

<style scoped>
.practice-page {
  padding: 30px;
}

.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.question-header {
  display: flex;
  justify-content: space-between;
  color: #666;
  margin-bottom: 15px;
}

.question-title {
  line-height: 1.8;
  margin-bottom: 25px;
}

.options {
  margin-bottom: 25px;
}

.option-item {
  display: block;
  margin: 10px 0;
  width: 100%;
  height: auto;
  padding: 12px;
  white-space: normal;
}

.actions {
  margin-top: 20px;
}

.result-box {
  margin-top: 15px;
  line-height: 1.8;
}

.analysis {
  padding: 15px;
  background: #f6f7f9;
  border-radius: 6px;
  white-space: pre-wrap;
  line-height: 1.8;
}
</style>