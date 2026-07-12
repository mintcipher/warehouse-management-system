import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 axios 实例
const request = axios.create({
    baseURL: 'http://localhost:8080', // 后端地址
    timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(config => {
    const token = localStorage.getItem('token')
    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
}, error => {
    return Promise.reject(error)
})

// 响应拦截器
request.interceptors.response.use(
    res => {
        const data = res.data
        // 如果返回的状态码不是200，说明接口有问题
        if (data.code !== 200) {
            ElMessage.error(data.message || data.msg || '请求失败')
            return Promise.reject(new Error(data.message || data.msg || '请求失败'))
        }
        return data
    },
    err => {
        if (err.response) {
            switch (err.response.status) {
                case 401:
                    ElMessage.error('未授权，请重新登录')
                    localStorage.removeItem('token')
                    window.location.href = '/login'
                    break
                case 403:
                    ElMessage.error('权限不足')
                    break
                case 404:
                    ElMessage.error('请求资源不存在')
                    break
                case 500:
                    ElMessage.error('服务器错误')
                    break
                default:
                    ElMessage.error(err.response.data?.msg || '请求失败')
            }
        } else if (err.code === 'ERR_NETWORK') {
            ElMessage.error('网络连接失败，请检查后端服务是否启动')
        } else {
            ElMessage.error('网络连接失败')
        }
        return Promise.reject(err)
    }
)

export default request