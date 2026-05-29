<template>
  <div class="page">
    <el-card>
      <div class="top-bar">
        <h2>拍照 / 图片导入题目</h2>

        <div>
          <el-button @click="goHome">返回首页</el-button>
          <el-button @click="goQuestionList">题库列表</el-button>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-form label-width="120px">
        <el-form-item label="选择图片">
          <el-upload
              ref="uploadRef"
              action="#"
              :auto-upload="false"
              :limit="1"
              :on-change="handleFileChange"
              :on-remove="handleFileRemove"
              accept="image/*"
          >
            <el-button type="primary">选择试卷图片</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持 jpg / png / jpeg 图片。单题图片用“单题导入”，整张试卷用“批量导入”。
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="科目">
          <el-input
              v-model="subject"
              placeholder="例如：Java / MySQL / 计算机网络"
              style="width: 300px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="ocrLoading" @click="ocrOnly">
            只识别文字
          </el-button>

          <el-button type="success" :loading="importLoading" @click="ocrImportAi">
            单题导入
          </el-button>

          <el-button type="warning" :loading="batchLoading" @click="ocrImportBatch">
            整张试卷批量导入
          </el-button>

          <el-button @click="clearAll">
            清空
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="previewUrl" style="margin-top: 20px">
      <h3>图片预览</h3>
      <img :src="previewUrl" class="preview-img" />
    </el-card>

    <el-card v-if="ocrText" style="margin-top: 20px">
      <h3>OCR 识别原文</h3>
      <div class="text-box">{{ ocrText }}</div>
    </el-card>

    <el-card v-if="importResult" style="margin-top: 20px">
      <h3>单题 AI 入库结果</h3>

      <el-descriptions border :column="1">
        <el-descriptions-item label="题目">
          {{ importResult.questionText }}
        </el-descriptions-item>

        <el-descriptions-item label="题型">
          {{ importResult.type }}
        </el-descriptions-item>

        <el-descriptions-item label="选项">
          <pre>{{ formatOptions(importResult.options) }}</pre>
        </el-descriptions-item>

        <el-descriptions-item label="答案">
          {{ importResult.answer }}
        </el-descriptions-item>

        <el-descriptions-item label="解析">
          <div class="analysis">{{ importResult.analysis }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="知识点">
          {{ importResult.knowledgePoints }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card v-if="batchResults.length > 0" style="margin-top: 20px">
      <h3>批量入库结果：共 {{ batchResults.length }} 道题</h3>

      <el-table :data="batchResults" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />

        <el-table-column prop="questionText" label="题目" min-width="300">
          <template #default="scope">
            <div class="question-text">
              {{ scope.row.questionText }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="options" label="选项" min-width="220">
          <template #default="scope">
            <pre>{{ formatOptions(scope.row.options) }}</pre>
          </template>
        </el-table-column>

        <el-table-column prop="answer" label="答案" width="80" />

        <el-table-column prop="analysis" label="解析" min-width="260">
          <template #default="scope">
            <div class="analysis">
              {{ scope.row.analysis }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="subject" label="科目" width="120" />
        <el-table-column prop="difficulty" label="难度" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'

const router = useRouter()

const uploadRef = ref(null)
const file = ref(null)
const previewUrl = ref('')
const subject = ref('')

const ocrText = ref('')
const importResult = ref(null)
const batchResults = ref([])

const ocrLoading = ref(false)
const importLoading = ref(false)
const batchLoading = ref(false)

const handleFileChange = uploadFile => {
  file.value = uploadFile.raw

  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }

  previewUrl.value = URL.createObjectURL(uploadFile.raw)
  ocrText.value = ''
  importResult.value = null
  batchResults.value = []
}

const handleFileRemove = () => {
  file.value = null

  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }

  previewUrl.value = ''
  ocrText.value = ''
  importResult.value = null
  batchResults.value = []
}

const buildFormData = () => {
  const formData = new FormData()
  formData.append('file', file.value)

  if (subject.value) {
    formData.append('subject', subject.value)
  }

  return formData
}

const parseOcrText = data => {
  if (!data) {
    return ''
  }

  if (typeof data === 'object') {
    return data.text || JSON.stringify(data, null, 2)
  }

  try {
    const obj = JSON.parse(data)
    return obj.text || data
  } catch (e) {
    return data
  }
}

const ocrOnly = async () => {
  if (!file.value) {
    ElMessage.warning('请先选择图片')
    return
  }

  ocrLoading.value = true

  try {
    const res = await request.post('/ocr/upload', buildFormData(), {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (res.code === 200) {
      ocrText.value = parseOcrText(res.data)
      ElMessage.success('OCR识别成功')
    } else {
      ElMessage.error(res.message || 'OCR识别失败')
    }
  } catch (e) {
    ElMessage.error('OCR请求失败，请确认 Python OCR 服务已启动')
  } finally {
    ocrLoading.value = false
  }
}

const ocrImportAi = async () => {
  if (!file.value) {
    ElMessage.warning('请先选择图片')
    return
  }

  importLoading.value = true
  importResult.value = null
  batchResults.value = []

  try {
    const res = await request.post('/ocr/import-ai', buildFormData(), {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (res.code === 200) {
      importResult.value = res.data
      ocrText.value = parseOcrText(res.data.rawText || res.data.ocrText || '')
      ElMessage.success('单题 OCR + AI 入库成功')
    } else {
      ElMessage.error(res.message || '导入失败')
    }
  } catch (e) {
    ElMessage.error('导入失败，请检查后端、Python OCR 和 AI Key')
  } finally {
    importLoading.value = false
  }
}

const ocrImportBatch = async () => {
  if (!file.value) {
    ElMessage.warning('请先选择图片')
    return
  }

  batchLoading.value = true
  importResult.value = null
  batchResults.value = []

  try {
    const res = await request.post('/ocr/import-ai/batch', buildFormData(), {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (res.code === 200) {
      batchResults.value = res.data || []
      ElMessage.success(`批量导入成功，共 ${batchResults.value.length} 道题`)
    } else {
      ElMessage.error(res.message || '批量导入失败')
    }
  } catch (e) {
    ElMessage.error('批量导入失败，请检查后端是否已新增 /ocr/import-ai/batch')
  } finally {
    batchLoading.value = false
  }
}

const formatOptions = options => {
  if (!options) {
    return ''
  }

  try {
    return JSON.parse(options).join('\n')
  } catch (e) {
    return options
  }
}

const clearAll = () => {
  file.value = null
  subject.value = ''
  ocrText.value = ''
  importResult.value = null
  batchResults.value = []

  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }

  previewUrl.value = ''

  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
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

.preview-img {
  max-width: 600px;
  max-height: 500px;
  border: 1px solid #ddd;
  border-radius: 6px;
}

.text-box {
  padding: 15px;
  background: #f6f7f9;
  border-radius: 6px;
  white-space: pre-wrap;
  line-height: 1.8;
}

.analysis {
  white-space: pre-wrap;
  line-height: 1.8;
}

.question-text {
  white-space: normal;
  word-break: break-all;
  line-height: 1.6;
}

pre {
  white-space: pre-wrap;
  margin: 0;
}
</style>