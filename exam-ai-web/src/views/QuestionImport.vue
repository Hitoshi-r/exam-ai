<template>
  <main class="page">
    <section class="hero">
      <div>
        <p class="eyebrow">Question Bank</p>
        <h1>导入题库</h1>
        <p class="subtle">支持单题录入和 Word 批量导入，适合把课堂讲义、练习卷快速整理成可练习题库。</p>
      </div>
      <div class="hero-actions">
        <el-button @click="router.push('/questions')">题库列表</el-button>
        <el-button type="primary" @click="router.push('/mobile')">手机端</el-button>
      </div>
    </section>

    <el-tabs v-model="activeTab" class="tabs">
      <el-tab-pane label="手动导入" name="manual">
        <section class="grid">
          <el-card class="panel" shadow="never">
            <template #header>
              <div class="panel-title">
                <span>题目信息</span>
                <el-tag type="info">单题</el-tag>
              </div>
            </template>

            <el-form :model="form" label-position="top">
              <el-form-item label="题干">
                <el-input v-model="form.questionText" type="textarea" :rows="5" placeholder="请输入题目内容" />
              </el-form-item>

              <div class="two-col">
                <el-form-item label="科目">
                  <el-input v-model="form.subject" placeholder="例如：Java / 英语 / 数学" />
                </el-form-item>
                <el-form-item label="题型">
                  <el-select v-model="form.type">
                    <el-option label="单选题" value="single" />
                    <el-option label="多选题" value="multiple" />
                    <el-option label="判断题" value="judge" />
                    <el-option label="填空题" value="fill" />
                    <el-option label="简答题" value="essay" />
                  </el-select>
                </el-form-item>
              </div>

              <div class="two-col">
                <el-form-item label="难度">
                  <el-select v-model="form.difficulty">
                    <el-option label="简单" value="easy" />
                    <el-option label="中等" value="medium" />
                    <el-option label="困难" value="hard" />
                  </el-select>
                </el-form-item>
                <el-form-item label="答案">
                  <el-input v-model="form.answer" placeholder="例如：A 或 A,B 或 正确" />
                </el-form-item>
              </div>

              <el-form-item label="解析">
                <el-input v-model="form.analysis" type="textarea" :rows="4" placeholder="请输入答案解析" />
              </el-form-item>

              <el-form-item label="知识点">
                <el-input v-model="knowledgePointsText" placeholder="多个知识点用逗号分隔" />
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="panel" shadow="never">
            <template #header>
              <div class="panel-title">
                <span>选项</span>
                <el-button size="small" @click="addOption">添加选项</el-button>
              </div>
            </template>

            <div v-if="form.type === 'judge'" class="judge-options">
              <el-radio-group v-model="form.answer">
                <el-radio-button label="T">正确</el-radio-button>
                <el-radio-button label="F">错误</el-radio-button>
              </el-radio-group>
            </div>

            <div v-else class="option-list">
              <div v-for="(item, index) in options" :key="item.key" class="option-row">
                <span class="option-key">{{ item.key }}</span>
                <el-input v-model="item.text" :placeholder="`选项 ${item.key}`" />
                <el-button text type="danger" :disabled="options.length <= 2" @click="removeOption(index)">删除</el-button>
              </div>
            </div>

            <div class="submit-row">
              <el-button type="primary" :loading="manualLoading" @click="submitManual">导入题库</el-button>
              <el-button @click="resetManual">清空</el-button>
            </div>
          </el-card>
        </section>
      </el-tab-pane>

      <el-tab-pane label="Word 批量导入" name="word">
        <section class="word-grid">
          <el-card class="panel" shadow="never">
            <template #header>
              <div class="panel-title">
                <span>上传 Word</span>
                <el-tag type="success">.doc / .docx</el-tag>
              </div>
            </template>

            <el-upload
              drag
              :auto-upload="false"
              :limit="1"
              :on-change="handleWordChange"
              :on-remove="handleWordRemove"
              :on-exceed="handleWordExceed"
              accept=".doc,.docx"
            >
              <div class="upload-icon">DOC</div>
              <div class="upload-text">拖拽 Word 文件到这里，或点击选择</div>
              <template #tip>
                <p class="upload-tip">建议格式：题干、A. 选项、B. 选项、答案：A、解析：说明。题与题之间空一行。</p>
              </template>
            </el-upload>

            <div class="word-settings">
              <el-input v-model="wordForm.subject" placeholder="科目，留空则为未分类" />
              <el-select v-model="wordForm.difficulty" placeholder="难度">
                <el-option label="简单" value="easy" />
                <el-option label="中等" value="medium" />
                <el-option label="困难" value="hard" />
              </el-select>
              <el-select v-model="wordForm.type" clearable placeholder="自动识别题型">
                <el-option label="自动识别" value="" />
                <el-option label="单选题" value="single" />
                <el-option label="多选题" value="multiple" />
                <el-option label="判断题" value="judge" />
              </el-select>
            </div>

            <el-button class="word-submit" type="primary" :loading="wordLoading" @click="submitWord">
              开始导入 Word
            </el-button>
          </el-card>

          <el-card class="panel" shadow="never">
            <template #header>
              <div class="panel-title">
                <span>导入结果</span>
                <el-button text @click="wordResult = null">清空结果</el-button>
              </div>
            </template>

            <el-empty v-if="!wordResult" description="导入后会显示识别结果" />
            <div v-else>
              <div class="result-stats">
                <div><strong>{{ wordResult.total }}</strong><span>识别题块</span></div>
                <div><strong>{{ wordResult.successCount }}</strong><span>成功</span></div>
                <div><strong>{{ wordResult.failedCount }}</strong><span>失败</span></div>
              </div>

              <el-alert
                v-if="wordResult.failedCount"
                title="部分题目未导入，请按错误提示调整 Word 格式后重试。"
                type="warning"
                :closable="false"
                show-icon
              />

              <div v-if="wordResult.errors?.length" class="errors">
                <p v-for="item in wordResult.errors" :key="item">{{ item }}</p>
              </div>

              <div v-if="wordResult.imported?.length" class="preview-list">
                <article v-for="(item, index) in wordResult.imported.slice(0, 5)" :key="index" class="preview-item">
                  <strong>{{ index + 1 }}. {{ item.questionText }}</strong>
                  <span>答案：{{ item.answer }} · {{ difficultyLabel(item.difficulty) }}</span>
                </article>
              </div>
            </div>
          </el-card>
        </section>
      </el-tab-pane>
    </el-tabs>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'

const router = useRouter()
const activeTab = ref('manual')
const manualLoading = ref(false)
const wordLoading = ref(false)
const knowledgePointsText = ref('')
const wordFile = ref(null)
const wordResult = ref(null)

const form = reactive({
  questionText: '',
  type: 'single',
  answer: '',
  analysis: '',
  subject: '',
  difficulty: 'medium'
})

const options = ref([
  { key: 'A', text: '' },
  { key: 'B', text: '' },
  { key: 'C', text: '' },
  { key: 'D', text: '' }
])

const wordForm = reactive({
  subject: '',
  difficulty: 'medium',
  type: ''
})

const addOption = () => {
  const key = String.fromCharCode(65 + options.value.length)
  options.value.push({ key, text: '' })
}

const removeOption = index => {
  options.value.splice(index, 1)
  options.value = options.value.map((item, itemIndex) => ({
    ...item,
    key: String.fromCharCode(65 + itemIndex)
  }))
}

const buildOptions = () => {
  if (form.type === 'judge') {
    return ['T. 正确', 'F. 错误']
  }
  return options.value
    .filter(item => item.text.trim())
    .map(item => `${item.key}. ${item.text.trim()}`)
}

const submitManual = async () => {
  if (!form.questionText.trim()) {
    ElMessage.warning('请填写题干')
    return
  }
  if (!form.answer.trim()) {
    ElMessage.warning('请填写答案')
    return
  }

  const optionArray = buildOptions()
  if (!['fill', 'essay', 'judge'].includes(form.type) && optionArray.length < 2) {
    ElMessage.warning('选择题至少需要两个选项')
    return
  }

  const knowledgePoints = knowledgePointsText.value
    .split(/[,，]/)
    .map(item => item.trim())
    .filter(Boolean)

  const body = {
    ...form,
    answer: form.answer.trim().toUpperCase(),
    options: JSON.stringify(optionArray),
    rawText: [form.questionText, ...optionArray, `答案：${form.answer}`, `解析：${form.analysis}`].join('\n'),
    aiAnalysis: form.analysis,
    knowledgePoints: JSON.stringify(knowledgePoints)
  }

  manualLoading.value = true
  try {
    const res = await request.post('/question/import', body)
    if (res.code === 200) {
      ElMessage.success('题目导入成功')
      resetManual()
    } else {
      ElMessage.error(res.message || '导入失败')
    }
  } finally {
    manualLoading.value = false
  }
}

const resetManual = () => {
  form.questionText = ''
  form.type = 'single'
  form.answer = ''
  form.analysis = ''
  form.subject = ''
  form.difficulty = 'medium'
  knowledgePointsText.value = ''
  options.value = [
    { key: 'A', text: '' },
    { key: 'B', text: '' },
    { key: 'C', text: '' },
    { key: 'D', text: '' }
  ]
}

const handleWordChange = uploadFile => {
  wordFile.value = uploadFile.raw
}

const handleWordRemove = () => {
  wordFile.value = null
}

const handleWordExceed = () => {
  ElMessage.warning('一次只能选择一个 Word 文件')
}

const submitWord = async () => {
  if (!wordFile.value) {
    ElMessage.warning('请先选择 Word 文件')
    return
  }

  const data = new FormData()
  data.append('file', wordFile.value)
  data.append('subject', wordForm.subject)
  data.append('difficulty', wordForm.difficulty)
  if (wordForm.type) {
    data.append('type', wordForm.type)
  }

  wordLoading.value = true
  try {
    const res = await request.post('/question/import-word', data, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res.code === 200) {
      wordResult.value = res.data
      ElMessage.success(`导入完成：成功 ${res.data.successCount} 题`)
    } else {
      ElMessage.error(res.message || 'Word 导入失败')
    }
  } finally {
    wordLoading.value = false
  }
}

const difficultyLabel = value => {
  return { easy: '简单', medium: '中等', hard: '困难' }[value] || value || '中等'
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 28px;
  background: #f5f7fb;
  color: #172033;
}

.hero {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: flex-end;
  margin-bottom: 20px;
}

.eyebrow {
  margin: 0 0 8px;
  font-size: 13px;
  font-weight: 700;
  color: #1677ff;
}

h1 {
  margin: 0;
  font-size: 34px;
  line-height: 1.2;
}

.subtle {
  max-width: 680px;
  margin: 10px 0 0;
  color: #637083;
  line-height: 1.7;
}

.hero-actions {
  display: flex;
  gap: 10px;
}

.tabs {
  background: #fff;
  border: 1px solid #e5e9f2;
  border-radius: 8px;
  padding: 8px 18px 22px;
}

.grid,
.word-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(340px, 0.8fr);
  gap: 18px;
}

.panel {
  border-radius: 8px;
}

.panel-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-weight: 700;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.option-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-row {
  display: grid;
  grid-template-columns: 34px 1fr auto;
  gap: 10px;
  align-items: center;
}

.option-key {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background: #eef5ff;
  color: #1677ff;
  font-weight: 700;
}

.judge-options,
.submit-row {
  margin-top: 18px;
}

.upload-icon {
  margin: 0 auto 10px;
  width: 58px;
  height: 58px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: #eef5ff;
  color: #1677ff;
  font-weight: 800;
}

.upload-text {
  color: #172033;
  font-weight: 700;
}

.upload-tip {
  margin: 10px 0 0;
  color: #637083;
  line-height: 1.7;
}

.word-settings {
  display: grid;
  grid-template-columns: 1fr 130px 150px;
  gap: 10px;
  margin-top: 18px;
}

.word-submit {
  width: 100%;
  margin-top: 14px;
}

.result-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 14px;
}

.result-stats div {
  padding: 14px;
  border-radius: 8px;
  background: #f6f8fb;
}

.result-stats strong {
  display: block;
  font-size: 26px;
  line-height: 1.2;
}

.result-stats span {
  color: #637083;
  font-size: 13px;
}

.errors {
  margin-top: 12px;
  padding: 12px;
  border-radius: 8px;
  background: #fff7e6;
  color: #8a4b00;
  line-height: 1.7;
}

.errors p {
  margin: 0;
}

.preview-list {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.preview-item {
  padding: 12px;
  border: 1px solid #e5e9f2;
  border-radius: 8px;
}

.preview-item strong,
.preview-item span {
  display: block;
}

.preview-item span {
  margin-top: 6px;
  color: #637083;
}

@media (max-width: 900px) {
  .page {
    padding: 16px;
  }

  .hero,
  .hero-actions {
    align-items: stretch;
    flex-direction: column;
  }

  .grid,
  .word-grid,
  .two-col,
  .word-settings {
    grid-template-columns: 1fr;
  }

  .option-row {
    grid-template-columns: 34px 1fr;
  }

  .option-row .el-button {
    grid-column: 2;
    justify-self: flex-start;
  }
}
</style>
