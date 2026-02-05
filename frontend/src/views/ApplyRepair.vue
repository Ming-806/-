<template>
  <div class="apply-repair-container">
    <el-card class="repair-form-card">
      <template #header>
        <div class="card-header">
          <span>申请报修</span>
        </div>
      </template>
      
      <el-form 
        :model="repairForm" 
        :rules="rules" 
        ref="repairFormRef"
        label-width="100px"
        class="repair-form"
      >
        <el-form-item label="报修标题" prop="title">
          <el-input
            v-model="repairForm.title"
            placeholder="请输入报修标题"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="问题描述" prop="description">
          <el-input
            v-model="repairForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述需要维修的问题"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="报修类型" prop="type">
          <el-select v-model="repairForm.type" placeholder="请选择报修类型" style="width: 100%">
            <el-option label="电器维修" value="electrical" />
            <el-option label="水管维修" value="plumbing" />
            <el-option label="家具维修" value="furniture" />
            <el-option label="网络问题" value="network" />
            <el-option label="其他问题" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="紧急程度" prop="priority">
          <el-radio-group v-model="repairForm.priority">
            <el-radio label="LOW">一般</el-radio>
            <el-radio label="MEDIUM">紧急</el-radio>
            <el-radio label="HIGH">非常紧急</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="选择学生" prop="studentId">
          <el-select v-model="repairForm.studentId" placeholder="请选择学生" style="width: 100%">
            <el-option
              v-for="student in students"
              :key="student.id || student.studentId"
              :label="`${student.name || '未知学生'} (${student.studentId || '无学号'})`"
              :value="student.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="选择房间" prop="roomId">
          <el-select v-model="repairForm.roomId" placeholder="请选择房间" style="width: 100%">
            <el-option
              v-for="room in rooms"
              :key="room.id"
              :label="`${room.buildingName || ''} ${room.roomNumber || ''}`.trim()"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input
            v-model="repairForm.contactPhone"
            placeholder="请输入联系电话"
            maxlength="11"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="submitRepair" :loading="loading">
            提交报修申请
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 提交成功提示 -->
    <el-dialog
      v-model="successDialogVisible"
      title="报修申请提交成功"
      width="400px"
      :show-close="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div style="text-align: center; padding: 20px 0;">
        <el-icon :size="60" color="#67C23A"><CircleCheck /></el-icon>
        <p style="margin-top: 20px; font-size: 16px;">报修申请已成功提交！</p>
        <p style="color: #666; margin-top: 10px;">维修人员会尽快联系您处理</p>
      </div>
      
      <template #footer>
        <div style="text-align: center;">
          <el-button type="primary" @click="goToMyRepairs">查看我的报修</el-button>
          <el-button @click="submitAnother">继续报修</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import axios from 'axios'

const router = useRouter()
const authStore = useAuthStore()
const repairFormRef = ref()
const loading = ref(false)
const successDialogVisible = ref(false)
const students = ref([])
const rooms = ref([])

// 加载学生列表
const loadStudents = async () => {
  try {
    const response = await axios.get('/api/students')
    
    // 改进的响应格式处理
    if (response.data && typeof response.data === 'object') {
      // 处理常见的API响应格式
      if (Array.isArray(response.data.data)) {
        students.value = response.data.data
      } else if (Array.isArray(response.data)) {
        students.value = response.data
      } else {
        // 如果是单个学生对象，放入数组中
        students.value = [response.data]
      }
    } else {
      students.value = []
    }
    
    console.log('加载的学生列表数量:', students.value.length)
    console.log('学生列表数据:', JSON.stringify(students.value.slice(0, 1), null, 2))
    
    // 确保学生列表中每个学生都有有效的id字段
    students.value = students.value.map(student => ({
      ...student,
      id: student.id || student.studentId || String(Math.random()).substring(2, 10) // 确保id字段存在
    }))
    
    // 设置默认学生信息的改进逻辑
    const user = authStore.user
    if (user) {
      console.log('当前用户信息:', JSON.stringify(user, null, 2))
      // 尝试通过多种方式匹配当前用户
      let currentStudent = null
      
      // 1. 尝试通过用户ID匹配
      if (user.id) {
        currentStudent = students.value.find(s => String(s.id) === String(user.id))
        console.log('通过用户ID匹配:', currentStudent ? '成功' : '失败')
      }
      
      // 2. 如果未找到且有studentId，尝试通过studentId匹配
      if (!currentStudent && user.studentId) {
        currentStudent = students.value.find(s => s.studentId && String(s.studentId) === String(user.studentId))
        console.log('通过studentId匹配:', currentStudent ? '成功' : '失败')
      }
      
      // 3. 如果未找到，使用列表中的第一个学生
      if (!currentStudent && students.value.length > 0) {
        currentStudent = students.value[0]
        console.log('使用第一个学生作为默认值')
      }
      
      if (currentStudent) {
        console.log('设置学生ID前的currentStudent.id:', currentStudent.id)
        repairForm.studentId = currentStudent.id
        console.log('设置后的repairForm.studentId:', repairForm.studentId)
        // 如果表单中没有联系电话，尝试从学生信息中获取
        if (!repairForm.contactPhone && currentStudent.phone) {
          repairForm.contactPhone = currentStudent.phone
        }
        console.log('默认选择的学生:', { id: currentStudent.id, name: currentStudent.name })
      } else {
        console.warn('未能找到合适的学生信息')
      }
    } else {
      console.warn('authStore.user 为 null')
      // 如果没有用户信息但有学生列表，直接使用第一个学生
      if (students.value.length > 0) {
        const firstStudent = students.value[0]
        repairForm.studentId = firstStudent.id
        console.log('没有用户信息，使用第一个学生:', { id: firstStudent.id, name: firstStudent.name })
      }
    }
  } catch (error) {
    console.error('获取学生列表失败:', error.message)
    if (error.response) {
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
    }
    ElMessage.error('获取学生信息失败，请稍后重试')
    // 失败时设置空数组，避免后续操作出错
    students.value = []
  }
}

// 加载房间列表
const loadRooms = async () => {
  try {
    const response = await axios.get('/api/rooms')
    
    // 改进的响应格式处理
    if (response.data && typeof response.data === 'object') {
      // 处理常见的API响应格式
      if (Array.isArray(response.data.data)) {
        rooms.value = response.data.data
      } else if (Array.isArray(response.data)) {
        rooms.value = response.data
      } else {
        // 如果是单个房间对象，放入数组中
        rooms.value = [response.data]
      }
    } else {
      rooms.value = []
    }
    
    console.log('加载的房间列表数量:', rooms.value.length)
    console.log('房间列表数据:', JSON.stringify(rooms.value.slice(0, 1), null, 2))
    
    // 设置默认房间信息的改进逻辑
    const user = authStore.user
    if (user) {
      let currentRoom = null
      
      // 1. 尝试通过用户的room.id匹配
      if (user.room && user.room.id) {
        const roomId = String(user.room.id)
        currentRoom = rooms.value.find(r => String(r.id) === roomId)
      }
      
      // 2. 如果用户有房间号信息，尝试通过房间号匹配
      if (!currentRoom && user.room) {
        const { buildingName, roomNumber } = user.room
        if (buildingName && roomNumber) {
          currentRoom = rooms.value.find(r => 
            r.buildingName === buildingName && r.roomNumber === roomNumber
          )
        }
      }
      
      // 3. 如果学生信息已选择，尝试查找该学生所在的房间
      if (!currentRoom && repairForm.studentId) {
        const selectedStudent = students.value.find(s => String(s.id) === String(repairForm.studentId))
        if (selectedStudent && selectedStudent.buildingName && selectedStudent.roomNumber) {
          currentRoom = rooms.value.find(r => 
            r.buildingName === selectedStudent.buildingName && 
            r.roomNumber === selectedStudent.roomNumber
          )
        }
      }
      
      // 4. 如果未找到，使用列表中的第一个房间
      if (!currentRoom && rooms.value.length > 0) {
        currentRoom = rooms.value[0]
      }
      
      if (currentRoom) {
        repairForm.roomId = currentRoom.id
        console.log('默认选择的房间:', { 
          id: currentRoom.id, 
          buildingName: currentRoom.buildingName, 
          roomNumber: currentRoom.roomNumber 
        })
      }
    }
  } catch (error) {
    console.error('获取房间列表失败:', error.message)
    if (error.response) {
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
    }
    ElMessage.error('获取房间信息失败，请稍后重试')
    // 失败时设置空数组，避免后续操作出错
    rooms.value = []
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadStudents()
  loadRooms()
})

const repairForm = reactive({
  title: '',
  description: '',
  type: '',
  priority: 'MEDIUM',
  contactPhone: '',
  studentId: '',
  roomId: ''
})

const rules = {
  title: [
    { required: true, message: '请输入报修标题', trigger: 'blur' },
    { min: 5, max: 50, message: '标题长度在 5 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入问题描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择报修类型', trigger: 'change' }
  ],
  priority: [
    { required: true, message: '请选择紧急程度', trigger: 'change' }
  ],
  contactPhone: [
    // 联系电话不再有任何限制，变为可选字段
  ],
  studentId: [
    { required: true, message: '请选择学生', trigger: 'change' }
  ],
  roomId: [
    { required: true, message: '请选择房间', trigger: 'change' }
  ]
}

const submitRepair = async () => {
  if (!repairFormRef.value) return
  
  try {
    // 表单验证
    const valid = await repairFormRef.value.validate()
    if (!valid) {
      console.warn('表单验证失败')
      return
    }
    
    loading.value = true
    
    // 简化的数据验证，确保ID字段存在且有效
    if (!repairForm.studentId || !repairForm.roomId) {
      ElMessage.error('请选择学生和房间信息')
      return
    }
    
    // 准备提交数据，使用扁平结构
    // 根据后端RepairRequest DTO要求，需要使用扁平的studentId和roomId字段
    // 后端会根据这些ID加载对应的实体对象
    const repairData = {
      // 基本报修信息
      title: repairForm.title.trim(),
      description: repairForm.description.trim(),
      type: repairForm.type,
      priority: repairForm.priority,
      contactPhone: repairForm.contactPhone.trim(),
      
      // 直接使用ID字段，这符合RepairRequest DTO的要求
      studentId: repairForm.studentId,
      roomId: repairForm.roomId
    }
    
    // 添加详细日志输出，验证数据结构是否符合后端要求
    console.log('提交的报修数据（扁平结构）:', JSON.stringify(repairData, null, 2))
    console.log('注意：使用扁平的studentId和roomId字段，符合RepairRequest DTO的要求')
    
    // 提交到后端API
    try {
      const response = await axios.post('/api/repairs', repairData)
      console.log('报修提交成功:', response.status, response.data)
      
      // 显示成功对话框
      successDialogVisible.value = true
      
    } catch (apiError) {
      // 细分API错误处理
      if (apiError.response) {
        console.error('API错误 - 状态:', apiError.response.status)
        console.error('API错误 - 数据:', apiError.response.data)
        
        // 提取并显示具体的错误信息
        if (apiError.response.data && apiError.response.data.message) {
          ElMessage.error(apiError.response.data.message)
        } else if (apiError.response.data && apiError.response.data.errors) {
          // 处理验证错误数组
          const messages = apiError.response.data.errors.map(e => 
            e.message || '验证失败'
          ).join('\n')
          ElMessage.error(messages)
        } else if (apiError.response.status === 400) {
          ElMessage.error('请求参数错误，请检查填写信息')
        } else if (apiError.response.status === 403) {
          ElMessage.error('没有权限提交报修申请')
        } else if (apiError.response.status === 404) {
          ElMessage.error('找不到请求的资源')
        } else if (apiError.response.status >= 500) {
          ElMessage.error('服务器错误，请稍后重试')
        } else {
          ElMessage.error(`提交失败: ${apiError.response.status}`)
        }
      } else if (apiError.request) {
        console.error('网络请求错误 - 未收到响应')
        ElMessage.error('网络连接失败，请检查网络设置')
      } else {
        console.error('请求配置错误:', apiError.message)
        ElMessage.error('请求配置错误，请刷新页面重试')
      }
    }
    
  } catch (error) {
    // 捕获其他可能的错误
    console.error('提交报修时发生未知错误:', error)
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  repairFormRef.value?.resetFields()
  repairForm.priority = 'MEDIUM'
}

const goToMyRepairs = () => {
  successDialogVisible.value = false
  // 跳转到报修记录页面
  router.push('/repair-records')
}

const submitAnother = () => {
  successDialogVisible.value = false
  resetForm()
}
</script>

<style scoped>
.apply-repair-container {
  padding: 20px;
}

.repair-form-card {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.repair-form {
  padding: 0 20px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}
</style>