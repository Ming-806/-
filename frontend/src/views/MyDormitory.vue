<template>
  <div class="my-dormitory-container">
    <!-- 宿舍信息卡片 -->
    <el-card class="dormitory-card" v-if="dormitoryInfo">
      <template #header>
        <div class="card-header">
          <span>我的宿舍信息</span>
          <el-tag :type="dormitoryInfo.status === 1 ? 'success' : 'info'">
            {{ dormitoryInfo.status === 1 ? '在住' : '已退宿' }}
          </el-tag>
        </div>
      </template>
      
      <div class="dormitory-content">
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="info-item">
              <div class="label">宿舍楼</div>
              <div class="value">{{ dormitoryInfo.buildingName || '未分配' }}</div>
            </div>
          </el-col>
          
          <el-col :span="8">
            <div class="info-item">
              <div class="label">房间号</div>
              <div class="value">{{ dormitoryInfo.roomNumber || '未分配' }}</div>
            </div>
          </el-col>
          
          <el-col :span="8">
            <div class="info-item">
              <div class="label">房间类型</div>
              <div class="value">{{ dormitoryInfo.roomType || '-' }}</div>
            </div>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <div class="info-item">
              <div class="label">床位号</div>
              <div class="value">{{ dormitoryInfo.bedNumber || '-' }}</div>
            </div>
          </el-col>
          
          <el-col :span="8">
            <div class="info-item">
              <div class="label">入住日期</div>
              <div class="value">{{ dormitoryInfo.checkInDate || '未入住' }}</div>
            </div>
          </el-col>
          
          <el-col :span="8">
            <div class="info-item">
              <div class="label">房间容量</div>
              <div class="value">{{ dormitoryInfo.capacity || '-' }}</div>
            </div>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <div class="info-item">
              <div class="label">当前入住人数</div>
              <div class="value">{{ dormitoryInfo.currentOccupancy || '0' }}</div>
            </div>
          </el-col>
          
          <el-col :span="8">
            <div class="info-item">
              <div class="label">房间状态</div>
              <div class="value">
                <el-tag :type="getRoomStatusTag(dormitoryInfo.roomStatus)">
                  {{ getRoomStatusText(dormitoryInfo.roomStatus) }}
                </el-tag>
              </div>
            </div>
          </el-col>
          
          <el-col :span="8">
            <div class="info-item">
              <div class="label">宿舍管理员</div>
              <div class="value">{{ dormitoryInfo.buildingManager || '-' }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>
    
    <!-- 未分配宿舍提示 -->
    <el-card class="no-dormitory-card" v-else>
      <template #header>
        <div class="card-header">
          <span>宿舍信息</span>
        </div>
      </template>
      
      <div class="no-dormitory-content">
        <el-empty description="您尚未分配宿舍" :image-size="200">
          <p style="color: #999; margin-top: 10px;">请联系宿舍管理员为您分配宿舍</p>
        </el-empty>
      </div>
    </el-card>
    
    <!-- 室友信息 -->
    <el-card class="roommates-card" v-if="dormitoryInfo && roommates.length > 0">
      <template #header>
        <div class="card-header">
          <span>室友信息</span>
          <span class="roommates-count">共 {{ roommates.length }} 人</span>
        </div>
      </template>
      
      <el-table :data="roommates" style="width: 100%">
          <el-table-column prop="studentId" label="学号" width="120" />
          <el-table-column prop="name" label="姓名" width="100" />
          <el-table-column prop="gender" label="性别" width="80">
            <template #default="{ row }">
              {{ isMale(row.gender) ? '男' : '女' }}
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="120" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button type="primary" link @click="viewRoommateDetail(row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
    </el-card>
    
    <!-- 室友详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="室友详情"
      width="500px"
      center
    >
      <el-descriptions border :column="1" v-if="currentRoommate">
        <el-descriptions-item label="学号">{{ currentRoommate.studentId }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ currentRoommate.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ isMale(currentRoommate.gender) ? '男' : '女' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentRoommate.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ currentRoommate.major || '-' }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ currentRoommate.className || '-' }}</el-descriptions-item>
        <el-descriptions-item label="床位号">{{ currentRoommate.bedNumber || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ formatDate(currentRoommate.checkInDate) || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'
import {
  House
} from '@element-plus/icons-vue'
import axios from 'axios'

// 格式化日期函数
const formatDate = (dateString) => {
  if (!dateString) return ''
  try {
    const date = new Date(dateString)
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    })
  } catch (error) {
    console.error('日期格式化错误:', error)
    return dateString
  }
}

const authStore = useAuthStore()

// 从auth store获取当前用户信息
const currentUser = computed(() => authStore.user)

// 宿舍信息 - 从用户信息中提取
const dormitoryInfo = ref(null)

// 室友信息
const roommates = ref([])

  // 获取房间状态标签类型
const getRoomStatusTag = (status) => {
  const statusMap = {
    'available': 'success',
    'occupied': 'info',
    'maintenance': 'warning',
    'unavailable': 'danger'
  }
  return statusMap[status] || 'info'
}

// 获取房间状态文本
const getRoomStatusText = (status) => {
  const statusMap = {
    'available': '可入住',
    'occupied': '已满员',
    'maintenance': '维修中',
    'unavailable': '不可用'
  }
  return statusMap[status] || '未知'
}



// 室友详情对话框相关状态
const currentRoommate = ref(null)
const detailVisible = ref(false)

// 检查是否为男性的函数，考虑大小写和不同表示方式
const isMale = (gender) => {
  if (!gender) return false
  // 转为小写后再比较，包含多种可能的男性表示方式
  const lowerGender = gender.toLowerCase()
  return ['male', 'm', '男'].includes(lowerGender) || gender === 'MALE'
}

// 查看室友详情
const viewRoommateDetail = async (roommate) => {
  // 设置当前室友数据
  currentRoommate.value = roommate
  // 显示详情对话框
  detailVisible.value = true
}







// 修改现有的 buildDormitoryInfo 函数
const buildDormitoryInfo = () => {
  if (!currentUser.value || !currentUser.value.room) {
    dormitoryInfo.value = null
    return false
  }
  
  const roomInfo = currentUser.value.room
  
  // 初始化入住日期为'未入住'
  let checkInDate = '未入住'
  
  // 首先尝试从currentUser获取checkInDate
  if (currentUser.value.checkInDate) {
    try {
      const date = new Date(currentUser.value.checkInDate)
      checkInDate = date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      })
    } catch (error) {
      console.error('日期格式化错误:', error)
      checkInDate = currentUser.value.checkInDate
    }
  } else {
    console.log('当前用户对象中没有checkInDate字段，将在loadDormitoryInfo中获取')
  }
  
  dormitoryInfo.value = {
    buildingName: roomInfo.buildingName || roomInfo.building?.buildingName || '未知',
    roomNumber: roomInfo.roomNumber,
    roomType: '学生宿舍',
    bedNumber: '未知',
    checkInDate: checkInDate, // 使用格式化后的日期
    capacity: roomInfo.capacity || 4,
    currentOccupancy: 0,
    roomStatus: 'occupied',
    status: currentUser.value.status === 1 || currentUser.value.status === '1' || currentUser.value.status === 'IN_SCHOOL' ? 1 : 0,
    roomId: roomInfo.id,
    lastUpdated: new Date().toISOString()
  }
  
  console.log('构建的宿舍信息:', dormitoryInfo.value)
  return true
}

// 获取房间实时状态
const updateRoomStatus = async () => {
  if (!dormitoryInfo.value || !dormitoryInfo.value.roomId) {
    return
  }
  
  try {
    // 获取房间详细信息以更新状态
    const roomResponse = await axios.get(`/api/rooms/${dormitoryInfo.value.roomId}`)
    const roomData = roomResponse.data.data || roomResponse.data
    
    if (roomData && dormitoryInfo.value) {
      // 更新房间容量
      if (roomData.capacity) {
        dormitoryInfo.value.capacity = roomData.capacity
      }
      
      // 根据房间实际状态和入住情况确定状态
      if (roomData.status === 0 || roomData.status === 'MAINTENANCE') {
        dormitoryInfo.value.roomStatus = 'maintenance'
      } else if (dormitoryInfo.value.currentOccupancy >= dormitoryInfo.value.capacity) {
        dormitoryInfo.value.roomStatus = 'occupied'
      } else if (dormitoryInfo.value.currentOccupancy > 0) {
        dormitoryInfo.value.roomStatus = 'available'
      } else {
        dormitoryInfo.value.roomStatus = 'available'
      }
      
      // 尝试从数据库获取管理员信息作为宿舍管理员
      try {
        // 调用API获取管理员信息
        const adminResponse = await axios.get('/api/admin')
        console.log('管理员信息API响应:', adminResponse.data)
        
        // 处理管理员信息
        if (adminResponse.data && (adminResponse.data.success || Array.isArray(adminResponse.data))) {
          const adminData = Array.isArray(adminResponse.data) ? 
            adminResponse.data[0] : 
            (adminResponse.data.data || adminResponse.data.admin || adminResponse.data[0]);
          
          if (adminData) {
            // 优先使用管理员的姓名或用户名
            const adminName = adminData.name || adminData.username || '管理员';
            dormitoryInfo.value.buildingManager = adminName;
            console.log('已从数据库获取管理员信息:', adminName)
          }
        }
      } catch (adminError) {
        console.error('获取管理员信息失败:', adminError)
        // 如果获取管理员信息失败，尝试使用房间数据中的管理员信息（如果有）
        if (roomData.building && roomData.building.manager) {
          dormitoryInfo.value.buildingManager = roomData.building.manager
        }
      }
    }
  } catch (error) {
    console.error('更新房间状态失败:', error)
    // 失败时不显示错误消息，避免干扰用户体验
  }
}

// 加载室友信息并更新房间状态
const loadRoommates = async () => {
  if (!dormitoryInfo.value || !dormitoryInfo.value.roomId) {
    roommates.value = []
    return
  }
  
  try {
    // 使用后端实际存在的接口获取房间的学生列表
    const response = await axios.get(`/api/rooms/${dormitoryInfo.value.roomId}/students`)
    const allStudents = response.data.data || []
    
    // 过滤出只有在校状态(status=1或'IN_SCHOOL')的学生
    const activeStudents = allStudents.filter(student => 
      student.status === 1 || student.status === '1' || student.status === 'IN_SCHOOL'
    )
    
    // 过滤掉当前用户自己作为室友
    roommates.value = activeStudents.filter(student => 
      student.studentId !== currentUser.value.studentId
    )
    
    // 实现床号自动分配 - 根据入住顺序分配床位号（支持床位补位）
    if (activeStudents.length > 0) {
      // 按入住日期排序学生列表（最新入住的排最后）
      const sortedStudents = [...activeStudents].sort((a, b) => {
        const dateA = a.checkInDate ? new Date(a.checkInDate) : new Date(0)
        const dateB = b.checkInDate ? new Date(b.checkInDate) : new Date(0)
        return dateA - dateB
      })
      
      // 更新当前入住人数为在校学生数量
      if (dormitoryInfo.value) {
        dormitoryInfo.value.currentOccupancy = sortedStudents.length
      }
      
      // 找到当前用户在排序后的列表中的索引，加1作为床号
      const currentUserIndex = sortedStudents.findIndex(student => 
        student.studentId === currentUser.value.studentId
      )
      
      // 如果找到了当前用户，分配床号
      if (currentUserIndex !== -1 && dormitoryInfo.value) {
        dormitoryInfo.value.bedNumber = (currentUserIndex + 1).toString()
      }
    }
    
    // 实时更新房间状态
    await updateRoomStatus()
  } catch (error) {
    console.error('获取室友信息失败:', error)
    ElMessage.error('获取室友信息失败')
    roommates.value = []
  }
}

// 修改 loadDormitoryInfo 函数，添加直接获取入住日期的逻辑
const loadDormitoryInfo = async () => {
  try {
    console.log('开始加载宿舍信息...')
    
    // 1. 先刷新学生信息，确保有最新的入住日期
    const refreshedUser = await refreshStudentInfo()
    console.log('刷新后的用户信息:', refreshedUser)
    
    // 2. 从auth store构建宿舍信息
    const hasDormitory = buildDormitoryInfo()
    
    if (hasDormitory) {
      console.log('宿舍信息构建成功')
      
      // 3. 额外检查：如果构建的宿舍信息中入住日期仍为'未入住'，尝试直接从API获取
      if (dormitoryInfo.value && dormitoryInfo.value.checkInDate === '未入住' && currentUser.value && currentUser.value.id) {
        console.log('尝试直接从API获取最新入住日期')
        try {
          // 直接调用API获取学生信息，特别关注checkInDate字段
          const studentResponse = await axios.get(`/api/students/${currentUser.value.id}`)
          console.log('直接API获取的学生信息:', studentResponse.data)
          
          if (studentResponse.data && studentResponse.data.success && studentResponse.data.data) {
            const studentData = studentResponse.data.data
            
            // 如果API返回了checkInDate字段，直接更新到显示信息中
            if (studentData.checkInDate) {
              try {
                const date = new Date(studentData.checkInDate)
                const formattedDate = date.toLocaleDateString('zh-CN', {
                  year: 'numeric',
                  month: 'long',
                  day: 'numeric'
                })
                dormitoryInfo.value.checkInDate = formattedDate
                console.log('已从API直接获取并更新入住日期:', formattedDate)
              } catch (error) {
                console.error('日期格式化错误:', error)
                dormitoryInfo.value.checkInDate = studentData.checkInDate
              }
            }
          }
        } catch (error) {
          console.error('直接获取入住日期失败:', error)
        }
      }
      
      // 4. 获取室友信息
      await loadRoommates()
      
      console.log('宿舍信息加载完成:', dormitoryInfo.value)
    } else {
      ElMessage.info('您尚未分配宿舍')
      dormitoryInfo.value = null
      roommates.value = []
    }
  } catch (error) {
    console.error('处理宿舍信息失败:', error)
    ElMessage.error('处理宿舍信息失败')
    dormitoryInfo.value = null
    roommates.value = []
  }
}

// 刷新学生信息函数 - 从Profile.vue复制过来
const refreshStudentInfo = async () => {
  try {
    if (!currentUser.value || !currentUser.value.id) {
      console.log('当前用户信息不完整，无法刷新')
      return
    }
    
    console.log('开始刷新学生信息，用户ID:', currentUser.value.id)
    
    // 调用API获取最新的学生信息
    const response = await axios.get('/api/students/' + currentUser.value.id)
    console.log('学生信息API响应:', response.data)
    
    if (response.data && response.data.success) {
      const updatedInfo = response.data.data || response.data
      console.log('更新的学生信息:', updatedInfo)
      
      // 更新当前用户信息
      authStore.updateUser(updatedInfo)
      
      // 重新构建宿舍信息，确保入住日期同步
      if (dormitoryInfo.value) {
        // 格式化入住日期
        let formattedDate = '未入住'
        if (updatedInfo.checkInDate) {
          try {
            const date = new Date(updatedInfo.checkInDate)
            formattedDate = date.toLocaleDateString('zh-CN', {
              year: 'numeric',
              month: 'long',
              day: 'numeric'
            })
          } catch (error) {
            console.error('日期格式化错误:', error)
            formattedDate = updatedInfo.checkInDate
          }
        }
        
        // 更新入住日期
        dormitoryInfo.value.checkInDate = formattedDate
        dormitoryInfo.value.lastUpdated = new Date().toISOString()
        
        console.log('入住日期已更新为:', dormitoryInfo.value.checkInDate)
      }
      
      return updatedInfo
    }
  } catch (error) {
    console.error('刷新学生信息失败:', error)
    // 不显示错误消息，避免干扰用户体验
  }
  return null
}

onMounted(async () => {
  // 确保从localStorage初始化auth状态
  authStore.initFromStorage()
  
  // 立即加载一次
  await loadDormitoryInfo()
  
  // 设置定时刷新，确保入住日期自动同步（每5分钟刷新一次）
  const refreshInterval = 5 * 60 * 1000 // 5分钟
  setInterval(async () => {
    if (dormitoryInfo.value && currentUser.value && currentUser.value.room) {
      console.log('定时刷新宿舍信息...')
      await refreshStudentInfo()
      buildDormitoryInfo() // 重新构建显示信息
    }
  }, refreshInterval)
})
</script>

<style scoped>
.my-dormitory-container {
  padding: 20px;
}

.dormitory-card,
.no-dormitory-card,
.roommates-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.roommates-count {
  color: #666;
  font-size: 14px;
}

.dormitory-content {
  padding: 0 20px;
}

.info-item {
  margin-bottom: 15px;
}

.label {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.value {
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.no-dormitory-content {
  text-align: center;
  padding: 40px 0;
}


</style>