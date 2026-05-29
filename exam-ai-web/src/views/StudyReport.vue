<template>
  <div class="page">
    <el-card>
      <div class="top-bar">
        <h2>学习报告</h2>
        <div>
          <el-button type="primary" @click="loadReport">刷新报告</el-button>
          <el-button @click="goHome">返回首页</el-button>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-statistic title="错题总数" :value="report.totalWrong || 0" />
        </el-col>

        <el-col :span="8">
          <el-statistic title="科目数量" :value="subjectCount" />
        </el-col>

        <el-col :span="8">
          <el-statistic title="趋势记录数" :value="trendCount" />
        </el-col>
      </el-row>
    </el-card>

    <el-card style="margin-top: 20px">
      <h3>科目错题分布</h3>

      <el-table :data="subjectRows" border>
        <el-table-column prop="subject" label="科目" />
        <el-table-column prop="count" label="错题数" />
      </el-table>
    </el-card>

    <el-card style="margin-top: 20px">
      <h3>错题趋势</h3>

      <el-table :data="report.trend || []" border>
        <el-table-column prop="date" label="日期" />
        <el-table-column prop="wrongCount" label="错题数" />
      </el-table>
    </el-card>

    <el-card style="margin-top: 20px">
      <h3>AI 学习建议</h3>
      <div class="suggestion">{{ report.suggestion || '暂无建议' }}</div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'

const router = useRouter()
const report = ref({})

const subjectRows = computed(() => {
  const stats = report.value.subjectStats || {}

  return Object.keys(stats).map(key => {
    return {
      subject: key,
      count: stats[key]
    }
  })
})

const subjectCount = computed(() => {
  return subjectRows.value.length
})

const trendCount = computed(() => {
  return report.value.trend ? report.value.trend.length : 0
})

const loadReport = async () => {
  const res = await request.get('/study/report')

  if (res.code === 200) {
    report.value = res.data || {}
  }
}

const goHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadReport()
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

.suggestion {
  padding: 15px;
  background: #f6f7f9;
  border-radius: 6px;
  white-space: pre-wrap;
  line-height: 1.8;
}
</style>