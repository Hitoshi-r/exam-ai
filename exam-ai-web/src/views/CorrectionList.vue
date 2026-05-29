<template>
  <div class="page">
    <el-card>
      <div class="top-bar">
        <h2>题库纠错管理</h2>

        <div>
          <el-button type="primary" @click="loadCorrections">
            刷新
          </el-button>

          <el-button @click="goHome">
            返回首页
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-table :data="corrections" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="userId" label="用户ID" width="90" />
        <el-table-column prop="questionId" label="题目ID" width="90" />

        <el-table-column prop="errorType" label="错误类型" width="110">
          <template #default="scope">
            <el-tag>{{ formatErrorType(scope.row.errorType) }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="oldContent" label="原内容" min-width="180">
          <template #default="scope">
            <div class="text-cell">{{ scope.row.oldContent }}</div>
          </template>
        </el-table-column>

        <el-table-column prop="suggestContent" label="建议内容" min-width="200">
          <template #default="scope">
            <div class="text-cell">{{ scope.row.suggestContent }}</div>
          </template>
        </el-table-column>

        <el-table-column prop="reason" label="原因" min-width="180">
          <template #default="scope">
            <div class="text-cell">{{ scope.row.reason }}</div>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="110">
          <template #default="scope">
            <el-tag :type="statusTagType(scope.row.status)">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createdTime" label="提交时间" width="180" />

        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button
                size="small"
                type="success"
                :disabled="scope.row.status !== 'pending'"
                @click="approve(scope.row)"
            >
              通过
            </el-button>

            <el-button
                size="small"
                type="danger"
                :disabled="scope.row.status !== 'pending'"
                @click="reject(scope.row)"
            >
              驳回
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api/request'

const router = useRouter()

const corrections = ref([])

const loadCorrections = async () => {
  const res = await request.get('/question/correction/list')

  if (res.code === 200) {
    corrections.value = res.data || []
  } else {
    ElMessage.error(res.message || '加载纠错列表失败')
  }
}

const approve = async row => {
  await ElMessageBox.confirm(
      `确认通过 ID=${row.id} 的纠错吗？`,
      '确认操作',
      {
        type: 'warning'
      }
  )

  const res = await request.post(`/question/correction/approve/${row.id}`)

  if (res.code === 200) {
    ElMessage.success('已通过')
    loadCorrections()
  } else {
    ElMessage.error(res.message || '操作失败')
  }
}

const reject = async row => {
  await ElMessageBox.confirm(
      `确认驳回 ID=${row.id} 的纠错吗？`,
      '确认操作',
      {
        type: 'warning'
      }
  )

  const res = await request.post(`/question/correction/reject/${row.id}`)

  if (res.code === 200) {
    ElMessage.success('已驳回')
    loadCorrections()
  } else {
    ElMessage.error(res.message || '操作失败')
  }
}

const formatErrorType = type => {
  const map = {
    question: '题干错误',
    options: '选项错误',
    answer: '答案错误',
    analysis: '解析错误',
    other: '其他问题'
  }

  return map[type] || type
}

const formatStatus = status => {
  const map = {
    pending: '待处理',
    approved: '已通过',
    rejected: '已驳回'
  }

  return map[status] || status
}

const statusTagType = status => {
  if (status === 'approved') {
    return 'success'
  }

  if (status === 'rejected') {
    return 'danger'
  }

  return 'warning'
}

const goHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadCorrections()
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

.text-cell {
  white-space: normal;
  word-break: break-all;
  line-height: 1.6;
}
</style>