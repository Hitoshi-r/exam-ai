<template>
  <div class="page">
    <el-card>
      <div class="top-bar">
        <h2>导入题库</h2>
        <div>
          <el-button @click="goQuestionList">题库列表</el-button>
          <el-button @click="goHome">返回首页</el-button>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="题目">
          <el-input
              v-model="form.questionText"
              type="textarea"
              :rows="4"
              placeholder="请输入题目内容"
          />
        </el-form-item>

        <el-form-item label="选项A">
          <el-input v-model="optionA" placeholder="例如：A. class" />
        </el-form-item>

        <el-form-item label="选项B">
          <el-input v-model="optionB" placeholder="例如：B. main" />
        </el-form-item>

        <el-form-item label="选项C">
          <el-input v-model="optionC" placeholder="例如：C. String" />
        </el-form-item>

        <el-form-item label="选项D">
          <el-input v-model="optionD" placeholder="例如：D. Hello" />
        </el-form-item>

        <el-form-item label="正确答案">
          <el-select v-model="form.answer" placeholder="请选择正确答案">
            <el-option label="A" value="A" />
            <el-option label="B" value="B" />
            <el-option label="C" value="C" />
            <el-option label="D" value="D" />
          </el-select>
        </el-form-item>

        <el-form-item label="答案解析">
          <el-input
              v-model="form.analysis"
              type="textarea"
              :rows="4"
              placeholder="请输入答案解析"
          />
        </el-form-item>

        <el-form-item label="科目">
          <el-input v-model="form.subject" placeholder="例如：Java / MySQL / 计算机网络" />
        </el-form-item>

        <el-form-item label="题型">
          <el-select v-model="form.type">
            <el-option label="单选题" value="single" />
            <el-option label="多选题" value="multiple" />
            <el-option label="判断题" value="judge" />
          </el-select>
        </el-form-item>

        <el-form-item label="难度">
          <el-select v-model="form.difficulty">
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="困难" value="hard" />
          </el-select>
        </el-form-item>

        <el-form-item label="知识点">
          <el-input
              v-model="knowledgePointsText"
              placeholder="例如：Java基础, 关键字, 类"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="submit">
            导入题库
          </el-button>

          <el-button @click="resetForm">
            清空
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'

const router = useRouter()

const loading = ref(false)

const optionA = ref('A. ')
const optionB = ref('B. ')
const optionC = ref('C. ')
const optionD = ref('D. ')
const knowledgePointsText = ref('')

const form = reactive({
  questionText: '',
  type: 'single',
  options: '',
  answer: '',
  analysis: '',
  subject: '',
  difficulty: 'easy',
  rawText: '',
  ocrScore: null,
  aiAnalysis: '',
  knowledgePoints: ''
})

const submit = async () => {
  if (!form.questionText) {
    ElMessage.warning('请输入题目')
    return
  }

  if (!optionA.value || !optionB.value || !optionC.value || !optionD.value) {
    ElMessage.warning('请填写完整 A/B/C/D 选项')
    return
  }

  if (!form.answer) {
    ElMessage.warning('请选择正确答案')
    return
  }

  const optionsArray = [
    optionA.value,
    optionB.value,
    optionC.value,
    optionD.value
  ]

  const knowledgePointsArray = knowledgePointsText.value
      ? knowledgePointsText.value.split(',').map(item => item.trim()).filter(item => item)
      : []

  const body = {
    ...form,
    options: JSON.stringify(optionsArray),
    knowledgePoints: JSON.stringify(knowledgePointsArray),
    rawText: form.questionText + '\n' + optionsArray.join('\n'),
    aiAnalysis: form.analysis
  }

  loading.value = true

  try {
    const res = await request.post('/question/import', body)

    if (res.code === 200) {
      ElMessage.success('题目导入成功')
      resetForm()
    } else {
      ElMessage.error(res.message || '导入失败')
    }
  } catch (e) {
    ElMessage.error('导入失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.questionText = ''
  form.type = 'single'
  form.options = ''
  form.answer = ''
  form.analysis = ''
  form.subject = ''
  form.difficulty = 'easy'
  form.rawText = ''
  form.ocrScore = null
  form.aiAnalysis = ''
  form.knowledgePoints = ''

  optionA.value = 'A. '
  optionB.value = 'B. '
  optionC.value = 'C. '
  optionD.value = 'D. '
  knowledgePointsText.value = ''
}

const goHome = () => {
  router.push('/home')
}

const goQuestionList = () => {
  router.push('/questions')
}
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
</style>