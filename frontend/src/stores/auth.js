import { defineStore } from 'pinia'
import { ref } from 'vue'
import axios from 'axios'

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const user = ref(null)
  const userType = ref('') // 'admin' 或 'student'

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (userData, type) => {
    user.value = userData
    userType.value = type
    localStorage.setItem('user', JSON.stringify(userData))
    localStorage.setItem('userType', type)
  }

  const adminLogin = async (adminId, password) => {
    try {
      const response = await axios.post('/api/admin/login', {
        username: adminId,
        password
      })

      if (response.data.success) {
        setToken(response.data.token) // 使用真实的JWT token
        setUser(response.data.admin, 'admin')
        return { success: true }
      } else {
        return { success: false, message: response.data.message || '登录失败' }
      }
    } catch (error) {
      if (error.response && error.response.status === 401) {
        return { success: false, message: '用户名或密码错误' }
      }
      return { success: false, message: '网络错误，请检查后端服务状态' }
    }
  }

  const studentLogin = async (studentId, password) => {
    try {
      const response = await axios.post('/api/students/login', {
        studentId,
        password
      })

      if (response.data.success) {
        setToken(response.data.token) // 使用真实的JWT token
        setUser(response.data.student, 'student')
        return { success: true }
      } else {
        return { success: false, message: response.data.message || '登录失败' }
      }
    } catch (error) {
      if (error.response && error.response.status === 401) {
        return { success: false, message: '学号或密码错误' }
      }
      return { success: false, message: '网络错误，请检查后端服务状态' }
    }
  }

  const logout = () => {
    token.value = ''
    user.value = null
    userType.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    localStorage.removeItem('userType')
  }

  const isAuthenticated = () => {
    return !!token.value
  }

  const isAdmin = () => {
    return userType.value === 'admin'
  }

  const isStudent = () => {
    return userType.value === 'student'
  }

  const getUserType = () => {
    return userType.value
  }

  // 初始化时从本地存储恢复状态
  const initFromStorage = () => {
    const storedToken = localStorage.getItem('token')
    const storedUser = localStorage.getItem('user')
    const storedUserType = localStorage.getItem('userType')
    
    if (storedToken) {
      token.value = storedToken
    }
    
    if (storedUser) {
      user.value = JSON.parse(storedUser)
    }
    
    if (storedUserType) {
      userType.value = storedUserType
    }
  }

  return {
    token,
    user,
    userType,
    setToken,
    setUser,
    adminLogin,
    studentLogin,
    logout,
    isAuthenticated,
    isAdmin,
    isStudent,
    getUserType,
    initFromStorage
  }
})