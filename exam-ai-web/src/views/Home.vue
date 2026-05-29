<template>
  <div class="page">
    <el-card>
      <h2>考试 AI 系统</h2>
      <p>欢迎使用考试 AI 学习平台。</p>

      <div class="nav-buttons">
        <el-button type="primary" @click="go('/ocr-import')">拍照导入题目</el-button>
        <el-button type="primary" @click="go('/questions')">题库管理</el-button>
        <el-button type="success" @click="go('/practice')">开始练题</el-button>
        <el-button type="warning" @click="go('/wrong')">错题本</el-button>
        <el-button type="info" @click="go('/ai-chat')">AI 老师</el-button>
        <el-button type="danger" @click="go('/report')">学习报告</el-button>
        <el-button type="primary" @click="go('/question-import')">导入题库</el-button>
        <el-button type="warning" @click="go('/corrections')">纠错管理</el-button>
        <el-button @click="logout">退出登录</el-button>
      </div>
    </el-card>

    <el-card style="margin-top: 20px">
      <h3>当前流程</h3>
      <el-steps :active="5" finish-status="success">
        <el-step title="登录" />
        <el-step title="题库" />
        <el-step title="练题" />
        <el-step title="错题" />
        <el-step title="AI分析" />
        <el-step title="学习报告" />
      </el-steps>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const go = path => {
  router.push(path)
}

const logout = () => {
  localStorage.removeItem('token')
  router.push('/login')
}
</script>

<style scoped>
.page {
  padding: 30px;
}

.nav-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 20px;
}
</style>