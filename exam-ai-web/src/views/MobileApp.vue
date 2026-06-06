<template>
  <main class="mobile-shell">
    <header class="top">
      <div>
        <p>Exam AI</p>
        <h1>今日练习</h1>
      </div>
      <button class="ghost-btn" type="button" @click="refreshAll">刷新</button>
    </header>

    <section class="stats">
      <div>
        <strong>{{ questions.length }}</strong>
        <span>题库</span>
      </div>
      <div>
        <strong>{{ stats.totalCount ?? 0 }}</strong>
        <span>已练</span>
      </div>
      <div>
        <strong>{{ accuracyText }}</strong>
        <span>正确率</span>
      </div>
    </section>

    <section v-if="loading" class="empty">正在加载题目...</section>
    <section v-else-if="!currentQuestion.id" class="empty">
      <h2>还没有题目</h2>
      <p>先在电脑端导入题库，再来手机端刷题。</p>
      <button type="button" @click="go('/question-import')">去导入</button>
    </section>

    <section v-else class="practice-card">
      <div class="question-meta">
        <span>{{ currentIndex + 1 }} / {{ questions.length }}</span>
        <span>{{ currentQuestion.subject || '未分类' }}</span>
        <span>{{ difficultyLabel(currentQuestion.difficulty) }}</span>
      </div>

      <h2>{{ currentQuestion.questionText }}</h2>

      <div v-if="isMultiple" class="options">
        <button
          v-for="item in optionList"
          :key="item.value"
          type="button"
          :class="{ active: selectedAnswers.includes(item.value) }"
          @click="toggleAnswer(item.value)"
        >
          <strong>{{ item.value }}</strong>
          <span>{{ trimOptionText(item.text) }}</span>
        </button>
      </div>

      <div v-else class="options">
        <button
          v-for="item in optionList"
          :key="item.value"
          type="button"
          :class="{ active: userAnswer === item.value }"
          @click="userAnswer = item.value"
        >
          <strong>{{ item.value }}</strong>
          <span>{{ trimOptionText(item.text) }}</span>
        </button>
      </div>

      <textarea v-if="isTextQuestion" v-model="userAnswer" rows="4" placeholder="输入你的答案"></textarea>

      <div class="actions">
        <button type="button" :disabled="currentIndex === 0" @click="prevQuestion">上一题</button>
        <button class="primary" type="button" :disabled="submitting" @click="submitAnswer">
          {{ submitting ? '提交中' : '提交' }}
        </button>
        <button type="button" :disabled="currentIndex === questions.length - 1" @click="nextQuestion">下一题</button>
      </div>
    </section>

    <section v-if="submitResult" class="result" :class="{ correct: submitResult.correct }">
      <strong>{{ submitResult.correct ? '回答正确' : '回答错误' }}</strong>
      <p>正确答案：{{ submitResult.correctAnswer }}</p>
      <p v-if="submitResult.analysis">{{ submitResult.analysis }}</p>
    </section>

    <nav class="bottom-nav">
      <button type="button" class="active" @click="go('/mobile')">练习</button>
      <button type="button" @click="go('/questions')">题库</button>
      <button type="button" @click="go('/wrong')">错题</button>
      <button type="button" @click="go('/ai-chat')">AI</button>
      <button type="button" @click="go('/report')">报告</button>
    </nav>
  </main>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'

const router = useRouter()
const questions = ref([])
const stats = ref({})
const currentIndex = ref(0)
const userAnswer = ref('')
const selectedAnswers = ref([])
const submitResult = ref(null)
const loading = ref(false)
const submitting = ref(false)

const currentQuestion = computed(() => questions.value[currentIndex.value] || {})
const isMultiple = computed(() => currentQuestion.value.type === 'multiple')
const isTextQuestion = computed(() => ['fill', 'essay'].includes(currentQuestion.value.type))
const accuracyText = computed(() => {
  const value = stats.value.accuracy ?? stats.value.correctRate
  if (value === undefined || value === null) {
    return '0%'
  }
  const number = Number(value)
  return Number.isNaN(number) ? `${value}` : `${Math.round(number * (number <= 1 ? 100 : 1))}%`
})

const optionList = computed(() => {
  const options = currentQuestion.value.options
  if (isTextQuestion.value) {
    return []
  }
  if (currentQuestion.value.type === 'judge' && (!options || options === '[]')) {
    return [
      { value: 'T', text: '正确' },
      { value: 'F', text: '错误' }
    ]
  }
  return parseOptions(options)
})

const parseOptions = options => {
  if (!options) {
    return []
  }
  let arr = []
  try {
    arr = JSON.parse(options)
  } catch (e) {
    arr = String(options).split('\n')
  }
  return arr
    .map(item => String(item).trim())
    .filter(Boolean)
    .map((text, index) => {
      const match = text.match(/^([A-Ha-hTtFf])[\.、)）:]\s*/)
      return {
        value: match ? match[1].toUpperCase() : String.fromCharCode(65 + index),
        text
      }
    })
}

const refreshAll = async () => {
  loading.value = true
  try {
    const [questionRes, statsRes] = await Promise.all([
      request.get('/question/list'),
      request.get('/practice/stats').catch(() => ({ code: 500, data: {} }))
    ])
    if (questionRes.code === 200) {
      questions.value = questionRes.data || []
      currentIndex.value = 0
      resetAnswer()
    }
    if (statsRes.code === 200) {
      stats.value = statsRes.data || {}
    }
  } finally {
    loading.value = false
  }
}

const submitAnswer = async () => {
  const answer = isMultiple.value ? selectedAnswers.value.sort().join('') : userAnswer.value.trim().toUpperCase()
  if (!answer) {
    ElMessage.warning('请先作答')
    return
  }

  submitting.value = true
  try {
    const res = await request.post('/practice/submit', {
      questionId: currentQuestion.value.id,
      userAnswer: answer,
      duration: 20
    })
    if (res.code === 200) {
      submitResult.value = res.data
      await request.get('/practice/stats').then(statsRes => {
        if (statsRes.code === 200) {
          stats.value = statsRes.data || {}
        }
      }).catch(() => {})
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } finally {
    submitting.value = false
  }
}

const toggleAnswer = value => {
  if (selectedAnswers.value.includes(value)) {
    selectedAnswers.value = selectedAnswers.value.filter(item => item !== value)
  } else {
    selectedAnswers.value.push(value)
  }
}

const trimOptionText = text => String(text).replace(/^([A-Ha-hTtFf])[\.、)）:]\s*/, '')

const resetAnswer = () => {
  userAnswer.value = ''
  selectedAnswers.value = []
  submitResult.value = null
}

const nextQuestion = () => {
  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value += 1
    resetAnswer()
  }
}

const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value -= 1
    resetAnswer()
  }
}

const difficultyLabel = value => ({ easy: '简单', medium: '中等', hard: '困难' }[value] || '中等')
const go = path => router.push(path)

onMounted(refreshAll)
</script>

<style scoped>
.mobile-shell {
  min-height: 100vh;
  padding: 18px 16px 86px;
  background: #f4f7fb;
  color: #101828;
  font-family: Inter, "PingFang SC", "Microsoft YaHei", sans-serif;
}

.top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
}

.top p {
  margin: 0 0 6px;
  color: #1677ff;
  font-weight: 800;
}

.top h1 {
  margin: 0;
  font-size: 28px;
}

button {
  border: 0;
  border-radius: 8px;
  min-height: 42px;
  padding: 0 14px;
  background: #fff;
  color: #172033;
  font-weight: 700;
}

button:disabled {
  opacity: 0.45;
}

.ghost-btn {
  border: 1px solid #d8e0ef;
}

.stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin: 18px 0;
}

.stats div {
  padding: 14px 12px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid #e5eaf3;
}

.stats strong,
.stats span {
  display: block;
}

.stats strong {
  font-size: 22px;
}

.stats span {
  margin-top: 4px;
  color: #667085;
  font-size: 13px;
}

.practice-card,
.empty,
.result {
  border: 1px solid #e5eaf3;
  border-radius: 8px;
  background: #fff;
  padding: 18px;
}

.empty {
  text-align: center;
  color: #667085;
}

.question-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 14px;
}

.question-meta span {
  padding: 5px 9px;
  border-radius: 8px;
  background: #eef5ff;
  color: #1677ff;
  font-size: 12px;
  font-weight: 700;
}

.practice-card h2 {
  margin: 0 0 18px;
  font-size: 20px;
  line-height: 1.55;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.options button {
  display: grid;
  grid-template-columns: 28px 1fr;
  gap: 10px;
  align-items: start;
  min-height: 52px;
  text-align: left;
  border: 1px solid #e5eaf3;
}

.options button.active {
  border-color: #1677ff;
  background: #eef5ff;
  color: #0958d9;
}

.options strong {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: #f2f4f7;
}

textarea {
  width: 100%;
  box-sizing: border-box;
  resize: vertical;
  border: 1px solid #d8e0ef;
  border-radius: 8px;
  padding: 12px;
  font-size: 15px;
}

.actions {
  display: grid;
  grid-template-columns: 1fr 1.2fr 1fr;
  gap: 10px;
  margin-top: 16px;
}

.primary {
  background: #1677ff;
  color: #fff;
}

.result {
  margin-top: 12px;
  border-color: #ffccc7;
  background: #fff1f0;
  line-height: 1.7;
}

.result.correct {
  border-color: #b7eb8f;
  background: #f6ffed;
}

.result p {
  margin: 6px 0 0;
}

.bottom-nav {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 10;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 6px;
  padding: 10px 12px calc(10px + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.96);
  border-top: 1px solid #e5eaf3;
}

.bottom-nav button {
  min-height: 44px;
  padding: 0;
  color: #667085;
}

.bottom-nav button.active {
  background: #eef5ff;
  color: #1677ff;
}

@media (min-width: 720px) {
  .mobile-shell {
    max-width: 440px;
    margin: 0 auto;
  }
}
</style>
