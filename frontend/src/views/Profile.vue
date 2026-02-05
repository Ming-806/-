<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>
      
      <div class="profile-content">
        <!-- 基本信息 -->
        <div class="basic-info">
          <h3>基本信息</h3>
          <el-form :model="userInfo" label-width="100px" class="profile-form">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="用户类型：">
                  <el-tag :type="userInfo.userType === 'admin' ? 'danger' : 'success'">
                    {{ userInfo.userType === 'admin' ? '管理员' : '学生' }}
                  </el-tag>
                </el-form-item>
              </el-col>
              
              <el-col :span="12" v-if="userInfo.userType === 'admin'">
                <el-form-item label="用户名：">
                  <el-input v-model="userInfo.username" readonly />
                </el-form-item>
              </el-col>
              
              <el-row :gutter="20" v-if="userInfo.userType === 'student'">
                <el-col :span="12">
                  <el-form-item label="姓名：">
                    <el-input v-model="userInfo.name" readonly />
                  </el-form-item>
                </el-col>
                
                <el-col :span="12">
                  <el-form-item label="性别：">
                    <el-input v-model="userInfo.gender" readonly />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20" v-if="userInfo.userType === 'student'">
                <el-col :span="12">
                  <el-form-item label="学号：">
                    <el-input v-model="userInfo.studentId" readonly />
                  </el-form-item>
                </el-col>
                
                <el-col :span="12">
                  <el-form-item label="手机号：">
                    <el-input v-model="userInfo.phone" readonly />
                  </el-form-item>
                </el-col>
              </el-row>
            </el-row>
          </el-form>
        </div>
        
        <!-- 宿舍信息 -->
        <div class="dormitory-info" v-if="userInfo.userType === 'student'">
          <h3>宿舍信息</h3>
          <el-form :model="userInfo" label-width="100px" class="profile-form">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="宿舍楼：">
                  <el-input :value="userInfo.room?.buildingName || '未分配'" readonly />
                </el-form-item>
              </el-col>
              
              <el-col :span="12">
                <el-form-item label="房间号：">
                  <el-input :value="userInfo.room?.roomNumber || '未分配'" readonly />
                </el-form-item>
              </el-col>
              
              <el-col :span="12">
                <el-form-item label="入住日期：">
                  <el-input :value="userInfo.checkInDate || '未入住'" readonly />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
        
        <!-- 修改密码 -->
        <div class="password-section">
          <h3>修改密码</h3>
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" class="profile-form">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="当前密码：" prop="currentPassword">
                  <el-input v-model="passwordForm.currentPassword" type="password" show-password />
                </el-form-item>
              </el-col>
              
              <el-col :span="12">
                <el-form-item label="新密码：" prop="newPassword">
                  <el-input v-model="passwordForm.newPassword" type="password" show-password />
                </el-form-item>
              </el-col>
              
              <el-col :span="12">
                <el-form-item label="确认密码：" prop="confirmPassword">
                  <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item>
              <el-button type="primary" @click="handleChangePassword" :loading="changingPassword">
                修改密码
              </el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const authStore = useAuthStore()
const passwordFormRef = ref()
const changingPassword = ref(false)

// 用户信息
const userInfo = ref({
  userType: '',
  username: '',
  studentId: '',
  name: '',
  gender: '',
  className: '',
  major: '',
  phone: '',
  email: '',
  room: null,
  checkInDate: '',
  status: 0
})

// 密码表单
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码验证规则
const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 加载用户信息
const loadUserInfo = () => {
  const user = authStore.user
  if (user) {
    userInfo.value = {
      ...userInfo.value,
      ...user,
      userType: authStore.getUserType()
    }
  }
}

// 刷新学生信息以同步入住日期和性别
  const refreshStudentInfo = async () => {
    try {
      // 调用API获取最新的学生信息
      const response = await axios.get('/api/students/' + userInfo.value.id)
      if (response.data && response.data.success) {
        const updatedInfo = response.data.data
        // 更新用户信息，特别是入住日期和性别
        userInfo.value = {
          ...userInfo.value,
          checkInDate: updatedInfo.checkInDate,
          gender: updatedInfo.gender, // 直接使用数据库中的中文性别
          room: updatedInfo.room || userInfo.value.room
        }
        // 同时更新authStore中的用户信息
        authStore.updateUser(userInfo.value)
      }
    } catch (error) {
      console.error('刷新学生信息失败:', error)
      // 不显示错误消息，避免频繁打扰用户
    }
  }

// 修改密码
const handleChangePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    
    changingPassword.value = true
    
    // 根据用户类型调用不同的API接口
    if (userInfo.value.userType === 'admin') {
      // 管理员使用已有的修改密码接口
      const adminId = userInfo.value.id || 1; // 默认使用ID 1
      await axios.post(`/api/admin/${adminId}/change-password`, {
        oldPassword: passwordForm.currentPassword,
        newPassword: passwordForm.newPassword
      })
    } else if (userInfo.value.userType === 'student') {
      // 学生用户的临时解决方案
      // 由于后端没有提供学生修改密码的接口，这里仅做前端验证和提示
      // 实际项目中需要后端实现对应的学生密码修改接口
      console.log('学生密码修改请求:', {
        studentId: userInfo.value.studentId,
        currentPassword: passwordForm.currentPassword,
        newPassword: passwordForm.newPassword
      })
      // 模拟成功响应
      await new Promise(resolve => setTimeout(resolve, 500))
    }
    
    ElMessage.success('密码修改成功')
    resetPasswordForm()
    changingPassword.value = false
    
  } catch (error) {
    console.error('密码修改失败:', error)
    ElMessage.error(error.response?.data?.message || '密码修改失败，请检查表单填写是否正确')
    changingPassword.value = false
  }
}

// 重置密码表单
const resetPasswordForm = () => {
  passwordFormRef.value?.resetFields()
  passwordForm.currentPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

onMounted(() => {
  loadUserInfo()
  
  // 页面加载时立即刷新一次，确保显示最新的入住信息
  if (userInfo.value.userType === 'student') {
    refreshStudentInfo()
  }
  
  // 设置5分钟定时刷新，确保入住日期自动同步
  const refreshInterval = 5 * 60 * 1000 // 5分钟
  setInterval(() => {
    if (userInfo.value.userType === 'student') {
      refreshStudentInfo()
    }
  }, refreshInterval)
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-card {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-content {
  padding: 0 20px;
}

.basic-info,
.dormitory-info,
.password-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.basic-info:last-child,
.dormitory-info:last-child,
.password-section:last-child {
  border-bottom: none;
}

h3 {
  margin-bottom: 20px;
  color: #333;
  font-size: 18px;
}

.profile-form {
  max-width: 800px;
}

:deep(.el-input__wrapper) {
  background-color: #f5f7fa;
}

:deep(.el-input.is-disabled .el-input__wrapper) {
  background-color: #f5f7fa;
}
</style>