<template>
  <div class="page">
    <el-card>
      <div class="top-bar">
        <h2>题库列表</h2>

        <div>
          <el-input
              v-model="keyword"
              placeholder="搜索题目"
              style="width: 240px; margin-right: 10px"
              clearable
          />

          <el-button type="primary" @click="searchQuestions">
            搜索
          </el-button>

          <el-button @click="loadQuestions">
            全部
          </el-button>

          <el-button type="success" @click="exportQuestions">
            导出题库
          </el-button>

          <el-button @click="goHome">
            返回首页
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-table :data="questions" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />

        <el-table-column prop="questionText" label="题目" min-width="300">
          <template #default="scope">
            <div class="question-text">
              {{ scope.row.questionText }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="subject" label="科目" width="100" />
        <el-table-column prop="type" label="题型" width="90" />
        <el-table-column prop="difficulty" label="难度" width="90" />
        <el-table-column prop="answer" label="答案" width="80" />

        <el-table-column label="操作" width="240">
          <template #default="scope">
            <el-button size="small" type="primary" @click="openEdit(scope.row)">
              编辑
            </el-button>

            <el-button size="small" type="warning" @click="openCorrection(scope.row)">
              纠错
            </el-button>

            <el-button size="small" type="danger" @click="deleteQuestion(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑题目弹窗 -->
    <el-dialog v-model="editDialogVisible" title="编辑题目" width="760px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="题目ID">
          <el-input v-model="editForm.id" disabled />
        </el-form-item>

        <el-form-item label="题目">
          <el-input
              v-model="editForm.questionText"
              type="textarea"
              :rows="4"
          />
        </el-form-item>

        <el-form-item label="选项">
          <el-input
              v-model="editForm.options"
              type="textarea"
              :rows="5"
              placeholder='例如：["A. class","B. main","C. String","D. Hello"]'
          />
        </el-form-item>

        <el-form-item label="答案">
          <el-input v-model="editForm.answer" placeholder="例如：A" />
        </el-form-item>

        <el-form-item label="解析">
          <el-input
              v-model="editForm.analysis"
              type="textarea"
              :rows="4"
          />
        </el-form-item>

        <el-form-item label="科目">
          <el-input v-model="editForm.subject" />
        </el-form-item>

        <el-form-item label="题型">
          <el-select v-model="editForm.type">
            <el-option label="单选题" value="single" />
            <el-option label="多选题" value="multiple" />
            <el-option label="判断题" value="judge" />
          </el-select>
        </el-form-item>

        <el-form-item label="难度">
          <el-select v-model="editForm.difficulty">
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="困难" value="hard" />
          </el-select>
        </el-form-item>

        <el-form-item label="知识点">
          <el-input
              v-model="editForm.knowledgePoints"
              placeholder='例如：["Java基础","关键字"]'
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">
          取消
        </el-button>

        <el-button type="primary" :loading="editLoading" @click="submitEdit">
          保存修改
        </el-button>
      </template>
    </el-dialog>

    <!-- 提交纠错弹窗 -->
    <el-dialog v-model="correctionDialogVisible" title="提交题库纠错" width="700px">
      <div v-if="currentQuestion">
        <el-alert
            title="请说明你发现的问题，提交后会进入纠错管理列表。"
            type="info"
            show-icon
            :closable="false"
            style="margin-bottom: 15px"
        />

        <el-form :model="correctionForm" label-width="110px">
          <el-form-item label="题目ID">
            <el-input :model-value="currentQuestion.id" disabled />
          </el-form-item>

          <el-form-item label="题目">
            <el-input
                :model-value="currentQuestion.questionText"
                type="textarea"
                :rows="3"
                disabled
            />
          </el-form-item>

          <el-form-item label="错误类型">
            <el-select v-model="correctionForm.errorType" placeholder="请选择错误类型">
              <el-option label="题干错误" value="question" />
              <el-option label="选项错误" value="options" />
              <el-option label="答案错误" value="answer" />
              <el-option label="解析错误" value="analysis" />
              <el-option label="其他问题" value="other" />
            </el-select>
          </el-form-item>

          <el-form-item label="原内容">
            <el-input
                v-model="correctionForm.oldContent"
                type="textarea"
                :rows="3"
                placeholder="原来的错误内容"
            />
          </el-form-item>

          <el-form-item label="建议内容">
            <el-input
                v-model="correctionForm.suggestContent"
                type="textarea"
                :rows="3"
                placeholder="你建议修改成什么"
            />
          </el-form-item>

          <el-form-item label="纠错原因">
            <el-input
                v-model="correctionForm.reason"
                type="textarea"
                :rows="3"
                placeholder="请说明为什么需要修改"
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="correctionDialogVisible = false">
          取消
        </el-button>

        <el-button type="primary" :loading="submitLoading" @click="submitCorrection">
          提交纠错
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api/request'

const router = useRouter()

const questions = ref([])
const keyword = ref('')

const editDialogVisible = ref(false)
const editLoading = ref(false)

const correctionDialogVisible = ref(false)
const submitLoading = ref(false)
const currentQuestion = ref(null)

const editForm = reactive({
  id: null,
  questionText: '',
  type: 'single',
  options: '',
  answer: '',
  analysis: '',
  subject: '',
  difficulty: 'medium',
  rawText: '',
  ocrScore: null,
  aiAnalysis: '',
  knowledgePoints: ''
})

const correctionForm = reactive({
  questionId: null,
  errorType: '',
  oldContent: '',
  suggestContent: '',
  reason: ''
})

const loadQuestions = async () => {
  const res = await request.get('/question/list')

  if (res.code === 200) {
    questions.value = res.data || []
  } else {
    ElMessage.error(res.message || '加载失败')
  }
}

const searchQuestions = async () => {
  if (!keyword.value) {
    loadQuestions()
    return
  }

  const res = await request.get('/question/search', {
    params: {
      keyword: keyword.value
    }
  })

  if (res.code === 200) {
    questions.value = res.data || []
  } else {
    ElMessage.error(res.message || '搜索失败')
  }
}

const openEdit = row => {
  editForm.id = row.id
  editForm.questionText = row.questionText || ''
  editForm.type = row.type || 'single'
  editForm.options = row.options || ''
  editForm.answer = row.answer || ''
  editForm.analysis = row.analysis || ''
  editForm.subject = row.subject || ''
  editForm.difficulty = row.difficulty || 'medium'
  editForm.rawText = row.rawText || ''
  editForm.ocrScore = row.ocrScore || null
  editForm.aiAnalysis = row.aiAnalysis || ''
  editForm.knowledgePoints = row.knowledgePoints || ''

  editDialogVisible.value = true
}

const submitEdit = async () => {
  if (!editForm.id) {
    ElMessage.warning('题目ID不能为空')
    return
  }

  if (!editForm.questionText) {
    ElMessage.warning('题目不能为空')
    return
  }

  if (!editForm.answer) {
    ElMessage.warning('答案不能为空')
    return
  }

  editLoading.value = true

  try {
    const res = await request.put('/question/update', {
      id: editForm.id,
      questionText: editForm.questionText,
      type: editForm.type,
      options: editForm.options,
      answer: editForm.answer,
      analysis: editForm.analysis,
      subject: editForm.subject,
      difficulty: editForm.difficulty,
      rawText: editForm.rawText,
      ocrScore: editForm.ocrScore,
      aiAnalysis: editForm.aiAnalysis,
      knowledgePoints: editForm.knowledgePoints
    })

    if (res.code === 200) {
      ElMessage.success('修改成功')
      editDialogVisible.value = false
      loadQuestions()
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } finally {
    editLoading.value = false
  }
}

const deleteQuestion = async row => {
  await ElMessageBox.confirm(
      `确认删除题目 ID=${row.id} 吗？`,
      '删除确认',
      {
        type: 'warning',
        confirmButtonText: '确认删除',
        cancelButtonText: '取消'
      }
  )

  const res = await request.delete(`/question/delete/${row.id}`)

  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadQuestions()
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

const openCorrection = row => {
  currentQuestion.value = row

  correctionForm.questionId = row.id
  correctionForm.errorType = ''
  correctionForm.oldContent = ''
  correctionForm.suggestContent = ''
  correctionForm.reason = ''

  correctionDialogVisible.value = true
}

const submitCorrection = async () => {
  if (!correctionForm.questionId) {
    ElMessage.warning('题目ID不能为空')
    return
  }

  if (!correctionForm.errorType) {
    ElMessage.warning('请选择错误类型')
    return
  }

  if (!correctionForm.suggestContent) {
    ElMessage.warning('请填写建议内容')
    return
  }

  submitLoading.value = true

  try {
    const res = await request.post('/question/correction/submit', {
      questionId: correctionForm.questionId,
      errorType: correctionForm.errorType,
      oldContent: correctionForm.oldContent,
      suggestContent: correctionForm.suggestContent,
      reason: correctionForm.reason
    })

    if (res.code === 200) {
      ElMessage.success('纠错提交成功')
      correctionDialogVisible.value = false
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } finally {
    submitLoading.value = false
  }
}

const exportQuestions = async () => {
  let exportData = questions.value

  if (!exportData || exportData.length === 0) {
    const res = await request.get('/question/list')

    if (res.code === 200) {
      exportData = res.data || []
    }
  }

  if (!exportData || exportData.length === 0) {
    ElMessage.warning('暂无题库数据可导出')
    return
  }

  const headers = [
    'ID',
    '题目',
    '选项',
    '答案',
    '解析',
    '科目',
    '题型',
    '难度',
    '知识点'
  ]

  const rows = exportData.map(item => {
    return [
      item.id,
      item.questionText,
      item.options,
      item.answer,
      item.analysis,
      item.subject,
      item.type,
      item.difficulty,
      item.knowledgePoints
    ]
  })

  const csvContent = [
    headers,
    ...rows
  ]
      .map(row => {
        return row.map(value => {
          const text = value === null || value === undefined ? '' : String(value)
          return `"${text.replace(/"/g, '""')}"`
        }).join(',')
      })
      .join('\n')

  const blob = new Blob(['\ufeff' + csvContent], {
    type: 'text/csv;charset=utf-8;'
  })

  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')

  link.href = url
  link.download = '题库导出.csv'
  link.click()

  URL.revokeObjectURL(url)

  ElMessage.success('题库导出成功')
}

const goHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadQuestions()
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
</style>