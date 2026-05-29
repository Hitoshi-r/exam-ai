import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
    baseURL: '',
    timeout: 180000
})

request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = 'Bearer ' + token
        }
        return config
    },
    error => Promise.reject(error)
)

request.interceptors.response.use(
    response => response.data,
    error => {
        console.error('请求失败：', error)

        if (error.response && error.response.status === 401) {
            ElMessage.error('登录已失效，请重新登录')
            localStorage.removeItem('token')
            if (window.location.pathname !== '/login') {
                window.location.href = '/login'
            }
        } else if (error.code === 'ECONNABORTED') {
            ElMessage.error('请求超时，OCR 或 AI 处理时间过长')
        } else if (error.response?.data?.message) {
            ElMessage.error(error.response.data.message)
        } else {
            ElMessage.error('请求失败，请检查后端服务')
        }

        return Promise.reject(error)
    }
)

export default request
