<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>考试 AI 系统</h2>

      <el-tabs v-model="activeTab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" label-width="70px">
            <el-form-item label="用户名">
              <el-input v-model="loginForm.username" placeholder="请输入用户名" clearable />
            </el-form-item>

            <el-form-item label="密码">
              <el-input
                  v-model="loginForm.password"
                  placeholder="请输入密码"
                  type="password"
                  show-password
                  @keyup.enter="login"
              />
            </el-form-item>

            <el-button type="primary" style="width: 100%" :loading="loginLoading" @click="login">
              登录
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" label-width="70px">
            <el-form-item label="用户名">
              <el-input v-model="registerForm.username" placeholder="至少 3 个字符" clearable />
            </el-form-item>

            <el-form-item label="昵称">
              <el-input v-model="registerForm.nickname" placeholder="可选，不填默认用户名" clearable />
            </el-form-item>

            <el-form-item label="密码">
              <el-input
                  v-model="registerForm.password"
                  placeholder="至少 6 个字符"
                  type="password"
                  show-password
              />
            </el-form-item>

            <el-form-item label="确认">
              <el-input
                  v-model="confirmPassword"
                  placeholder="再次输入密码"
                  type="password"
                  show-password
                  @keyup.enter="register"
              />
            </el-form-item>

            <el-button type="success" style="width: 100%" :loading="registerLoading" @click="register">
              注册账号
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '../api/request'

const router = useRouter()
const activeTab = ref('login')
const loginLoading = ref(false)
const registerLoading = ref(false)
const confirmPassword = ref('')

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  nickname: '',
  password: ''
})

const login = async () => {
  const username = loginForm.username.trim()
  const password = loginForm.password

  if (!username || !password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  loginLoading.value = true
  try {
    const res = await request.post('/user/login', { username, password })
    if (res.code === 200) {
      localStorage.setItem('token', res.data)
      ElMessage.success('登录成功')
      router.push('/home')
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } finally {
    loginLoading.value = false
  }
}

const register = async () => {
  const username = registerForm.username.trim()
  const nickname = registerForm.nickname.trim()
  const password = registerForm.password

  if (username.length < 3) {
    ElMessage.warning('用户名至少 3 个字符')
    return
  }
  if (password.length < 6) {
    ElMessage.warning('密码至少 6 个字符')
    return
  }
  if (password !== confirmPassword.value) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }

  registerLoading.value = true
  try {
    const res = await request.post('/user/register', { username, nickname, password })
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      loginForm.username = username
      loginForm.password = password
      activeTab.value = 'login'
      registerForm.username = ''
      registerForm.nickname = ''
      registerForm.password = ''
      confirmPassword.value = ''
    } else {
      ElMessage.error(res.message || '注册失败')
    }
  } finally {
    registerLoading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eef2ff, #f8fafc);
}

.login-card {
  width: 420px;
}

h2 {
  text-align: center;
  margin-bottom: 24px;
}
</style>
