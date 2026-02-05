<template>
  <div class="student-management">
    <div class="page-header">
      <h2>学生管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加学生
      </el-button>
    </div>
    
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="学号">
          <el-input
            v-model="filterForm.studentId"
            placeholder="请输入学号"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="姓名">
          <el-input
            v-model="filterForm.name"
            placeholder="请输入姓名"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="宿舍楼">
          <el-select v-model="filterForm.buildingId" placeholder="请选择宿舍楼" clearable style="width: 200px;">
            <el-option 
              v-for="building in buildings" 
              :key="building.id" 
              :label="building.buildingName" 
              :value="building.id.toString()"
              :formatter="(option) => option.label"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 学生列表 -->
    <el-card>
      <el-table :data="studentList" stripe v-loading="loading">
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="buildingName" label="宿舍楼" width="120" />
        <el-table-column prop="roomNumber" label="房间号" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'IN_SCHOOL' ? 'success' : 'info'">
              {{ row.status === 'IN_SCHOOL' ? '在校' : '离校' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkInDate" label="入住日期" width="120" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
            <el-button size="small" type="warning" @click="handleCheckOut(row)" :disabled="row.status !== 'IN_SCHOOL'">退宿</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        :model="studentForm"
        :rules="rules"
        ref="formRef"
        label-width="100px"
      >
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="studentForm.studentId" placeholder="请输入学号" />
        </el-form-item>
        
        <el-form-item label="姓名" prop="name">
          <el-input v-model="studentForm.name" placeholder="请输入姓名" />
        </el-form-item>
        
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="studentForm.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="电话" prop="phone">
          <el-input v-model="studentForm.phone" placeholder="请输入电话" />
        </el-form-item>
        
        <el-form-item label="宿舍楼" prop="buildingId">
          <el-select 
            v-model="studentForm.buildingId" 
            placeholder="请选择宿舍楼"
            @change="handleBuildingChange"
          >
            <el-option
              v-for="building in buildings"
              :key="building.id"
              :label="building.buildingName"
              :value="building.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="房间号" prop="roomId">
          <el-select 
            v-model="studentForm.roomId" 
            placeholder="请选择房间"
            :disabled="!studentForm.buildingId"
            :loading="roomsLoading"
          >
            <el-option
              v-for="room in availableRooms"
              :key="room.id"
              :label="`${room.roomNumber} (${room.availableBeds}个空床)`"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="studentForm.status">
            <el-radio label="IN_SCHOOL">在校</el-radio>
            <el-radio label="LEFT_SCHOOL">离校</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const filterForm = reactive({
  studentId: '',
  name: '',
  buildingId: ''
})

const studentForm = reactive({
  id: '',
  studentId: '',
  name: '',
  gender: 'MALE',
  phone: '',
  buildingId: '',
  roomId: '',
  status: 'IN_SCHOOL'
})

const rules = {
  studentId: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  buildingId: [{ required: false, message: '请选择宿舍楼', trigger: 'change' }],
  roomId: [{ required: false, message: '请选择房间', trigger: 'change' }]
}

const studentList = ref([])
const buildings = ref([])
const availableRooms = ref([])
const loading = ref(false)
const roomsLoading = ref(false)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

// 获取宿舍楼列表
const fetchBuildings = async () => {
  try {
    const response = await axios.get('/api/buildings')
    console.log('宿舍楼API响应:', response.data)
    
    // 根据API结构调整
    buildings.value = response.data.data || response.data || []
    
    // 调试：查看数据格式
    if (buildings.value.length > 0) {
      console.log('第一个宿舍楼:', buildings.value[0])
      console.log('字段名:', Object.keys(buildings.value[0]))
    }
    
  } catch (error) {
    console.error('获取宿舍楼列表失败:', error)
    ElMessage.error('获取宿舍楼列表失败')
    buildings.value = []
  }
}

// 获取学生列表
const fetchStudents = async () => {
  loading.value = true
  try {
    console.log('开始获取学生列表，页码:', pagination.current - 1)
    
    const response = await axios.get('/api/students/page', {
      params: {
        page: pagination.current - 1,
        size: pagination.size
      }
    })
    
    console.log('学生API原始响应:', response.data)
    
    if (response.data && response.data.content) {
        // 详细处理每个学生
        console.log('完整API响应数据结构:', response.data)
        console.log('API返回的原始数据长度:', response.data.content.length)
        console.log('API返回的数据示例:', response.data.content[0] ? JSON.stringify(response.data.content[0], null, 2) : '无数据')
        
        studentList.value = response.data.content.map((student, index) => {
          console.log(`处理第${index + 1}个学生，ID:`, student.id || student.studentId || '未知', '完整学生对象:', student)
        
        // 获取房间信息 - 可能有几种情况
        let roomInfo = null
        if (student.room) {
          roomInfo = student.room
        } else if (response.data.room) {
          roomInfo = response.data.room
        }
        
        // 获取宿舍楼信息
        let buildingName = '未知'
        let roomNumber = '未知'
        
        // 优先从student直接获取房间号
        if (student.roomNumber) {
          roomNumber = student.roomNumber
          console.log(`从student直接获取房间号: ${roomNumber}`)
        }
        
        // 从roomInfo获取房间号和宿舍楼信息
        if (roomInfo) {
          if (roomInfo.roomNumber) {
            roomNumber = roomInfo.roomNumber
            console.log(`从roomInfo获取房间号: ${roomNumber}`)
          }
          if (roomInfo.building) {
            buildingName = roomInfo.building.buildingName || '未知'
          }
        }
        
        // 从student.building获取宿舍楼信息
        if (student.building) {
          buildingName = student.building.buildingName || '未知'
        } 
        // 从student.buildingName获取宿舍楼名称
        else if (student.buildingName) {
          buildingName = student.buildingName
        }
        // 支持building_name字段
        else if (student.building_name) {
          buildingName = student.building_name
          console.log(`从student.building_name获取宿舍楼名: ${buildingName}`)
        }
        
        // 处理可能的嵌套房间信息结构
        if (roomNumber === '未知') {
          // 检查其他可能的房间信息路径
          if (student.room?.roomNumber) {
            roomNumber = student.room.roomNumber
            console.log(`从student.room获取房间号: ${roomNumber}`)
          } else if (student.dormRoom?.roomNumber) {
            roomNumber = student.dormRoom.roomNumber
            console.log(`从student.dormRoom获取房间号: ${roomNumber}`)
          }
        }
        
        console.log(`学生${student.name}的最终房间号: ${roomNumber}, 宿舍楼: ${buildingName}`)
        
        // 处理状态
        let statusText = 'IN_SCHOOL'
        if (student.status === 1 || student.status === '1') {
          statusText = 'IN_SCHOOL'
        } else if (student.status === 0 || student.status === '0') {
          statusText = 'LEFT_SCHOOL'
        }
        
        // 如果学生已退宿，清空宿舍楼和房间号信息
        if (statusText === 'LEFT_SCHOOL') {
          buildingName = ''
          roomNumber = ''
        }
        
        // 处理性别（现在数据库直接存储中文性别值）
        let genderText = student.gender
        
        return {
          id: student.id,
          studentId: student.studentId,
          name: student.name,
          gender: genderText,
          phone: student.phone,
          buildingName: buildingName,
          roomNumber: roomNumber,
          status: statusText,
          checkInDate: student.checkInDate ? 
                      new Date(student.checkInDate).toLocaleDateString('zh-CN') : '',
          // 保存原始数据用于编辑
          room: roomInfo,
          building: student.building,
          rawData: student // 保存原始数据用于调试
        }
      })
      
      pagination.total = response.data.totalElements || 0
      console.log('处理后学生列表:', studentList.value)
      
      // 检查是否有房间信息
      if (studentList.value.length > 0) {
        console.log('第一个学生的房间信息:', studentList.value[0].room)
        console.log('第一个学生的宿舍楼:', studentList.value[0].buildingName)
      }
      
    } else {
      console.warn('API返回数据格式不正确:', response.data)
      studentList.value = []
      pagination.total = 0
    }
  } catch (error) {
    ElMessage.error('获取学生列表失败')
    console.error('获取学生列表失败:', error)
    console.error('错误详情:', error.response?.data)
    studentList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 获取可用房间
const fetchAvailableRooms = async (buildingId, currentRoomId = null) => {
  if (!buildingId) {
    availableRooms.value = []
    return
  }
  
  roomsLoading.value = true
  try {
    const response = await axios.get(`/api/rooms/building/${buildingId}`)
    console.log('可用房间响应:', response.data)
    
    const roomsData = response.data.data || response.data || []
    
    // 过滤出有空床位且状态不为已满或维修中的房间，同时保留当前学生的房间
    availableRooms.value = roomsData
      .filter(room => {
        // 计算空床位数
        const availableBeds = room.availableBeds || (room.capacity - (room.currentOccupancy || 0));
        // 获取房间状态
        const roomStatus = room.status || '';
        
        console.log(`房间${room.roomNumber} - 状态: ${roomStatus}, 容量: ${room.capacity}, 当前人数: ${room.currentOccupancy}, 空床位: ${availableBeds}`);
        
        // 房间可用的条件：
        // 1. 有空床位
        // 2. 房间状态不是维修中(MAINTENANCE)
        // 3. 或者是当前学生的房间（即使已满）
        return (availableBeds > 0 || room.id == currentRoomId) && roomStatus !== 'MAINTENANCE';
      })
      .map(room => {
        const availableBeds = room.availableBeds || (room.capacity - (room.currentOccupancy || 0));
        return {
          id: room.id,
          roomNumber: room.roomNumber,
          availableBeds: availableBeds
        };
      })
    
    console.log('过滤后的可用房间:', availableRooms.value)
    
    if (availableRooms.value.length === 0) {
      ElMessage.warning('该宿舍楼暂无空余床位')
    }
    
  } catch (error) {
    console.error('获取房间失败:', error)
    ElMessage.error('获取房间失败')
    availableRooms.value = []
  } finally {
    roomsLoading.value = false
  }
}

// 宿舍楼变化处理
const handleBuildingChange = (buildingId) => {
  studentForm.roomId = '' // 清空房间选择
  if (buildingId) {
    fetchAvailableRooms(buildingId, studentForm.roomId)
  } else {
    availableRooms.value = []
  }
}

onMounted(() => {
  fetchStudents()
  fetchBuildings()
})

const handleSearch = async () => {
  loading.value = true
  pagination.current = 1
  
  try {
    console.log('搜索条件:', filterForm)
    
    // 情况1: 只有宿舍楼条件（需要特殊处理）
    if (filterForm.buildingId && !filterForm.studentId && !filterForm.name) {
      console.log('只有宿舍楼条件，使用备用搜索方案')
      await searchByBuildingOnly()
      return
    }
    
    // 情况2: 其他搜索条件（学号、姓名等）
    let response
    let searchKeyword = ''
    
    if (filterForm.studentId) {
      searchKeyword = filterForm.studentId
    } else if (filterForm.name) {
      searchKeyword = filterForm.name
    }
    
    console.log('搜索关键词:', searchKeyword)
    
    if (searchKeyword) {
      // 如果有学号或姓名，使用API搜索
      response = await axios.get('/api/students/search', {
        params: {
          keyword: searchKeyword,
          page: 0,
          size: pagination.size
        }
      })
    } else {
      // 无任何条件，获取所有
      response = await axios.get('/api/students/page', {
        params: {
          page: 0,
          size: pagination.size
        }
      })
    }
    
    if (response.data && response.data.content) {
      let filteredStudents = response.data.content
      
      // 如果有buildingId，在客户端再次筛选
      if (filterForm.buildingId) {
        console.log('客户端按buildingId筛选:', filterForm.buildingId)
        filteredStudents = filteredStudents.filter(student => {
          // 检查所有可能的buildingId位置
          const studentBuildingId =
            student.building?.id ||
            student.buildingId ||
            student.room?.building?.id ||
            student.room?.buildingId
          
          return studentBuildingId == filterForm.buildingId
        })
      }
      
      // 处理数据显示
      studentList.value = filteredStudents.map(student => {
        // 提取建筑信息 - 优先使用building_name
        const buildingName = student.building_name ||
                           student.buildingName ||
                           student.building?.buildingName ||
                           student.room?.building?.buildingName ||
                           '未知'
        
        // 提取房间信息
        const roomNumber = student.roomNumber ||
                           student.room_number ||
                           student.room?.roomNumber ||
                           student.room?.room_number ||
                           '未知'
        
        return {
          id: student.id,
          studentId: student.studentId,
          name: student.name,
          gender: student.gender,
          phone: student.phone || '',
          buildingName: buildingName,
          roomNumber: roomNumber,
          status: student.status === 1 ? 'IN_SCHOOL' : 'LEFT_SCHOOL',
          checkInDate: student.checkInDate ? 
                       new Date(student.checkInDate).toLocaleDateString('zh-CN') : '',
          room: student.room,
          building: student.building,
          rawData: student
        }
      })
      
      pagination.total = filteredStudents.length
      console.log('搜索完成，显示', studentList.value.length, '名学生')
    } else {
      studentList.value = []
      pagination.total = 0
    }
    
  } catch (error) {
    ElMessage.error('搜索失败')
    console.error('搜索失败:', error)
  } finally {
    loading.value = false
  }
}

// 新增：只有宿舍楼条件的搜索函数
const searchByBuildingOnly = async () => {
  console.log('执行宿舍楼专用搜索...')
  
  try {
    // 获取所有学生数据
    const response = await axios.get('/api/students/page', {
      params: {
        page: 0,
        size: 1000 // 获取足够的数据
      }
    })
    
    if (response.data && response.data.content) {
      // 按buildingId筛选
      const filteredStudents = response.data.content.filter(student => {
        // 检查所有可能的buildingId位置
        const studentBuildingId =
          student.building?.id ||
          student.buildingId ||
          student.room?.building?.id ||
          student.room?.buildingId
        
        return studentBuildingId == filterForm.buildingId
      })
      
      console.log('按宿舍楼筛选结果:', filteredStudents.length, '名学生')
      
      // 分页处理
      const total = filteredStudents.length
      const startIndex = (pagination.current - 1) * pagination.size
      const endIndex = Math.min(startIndex + pagination.size, total)
      const pageStudents = filteredStudents.slice(startIndex, endIndex)
      
      // 处理数据显示
      studentList.value = pageStudents.map(student => {
        const buildingName = student.building_name ||
                           student.buildingName ||
                           student.building?.buildingName ||
                           '未知'
        
        const roomNumber = student.roomNumber ||
                           student.room_number ||
                           student.room?.roomNumber ||
                           '未知'
        
        return {
          id: student.id,
          studentId: student.studentId,
          name: student.name,
          gender: student.gender,
          phone: student.phone || '',
          buildingName: buildingName,
          roomNumber: roomNumber,
          status: student.status === 1 ? 'IN_SCHOOL' : 'LEFT_SCHOOL',
          checkInDate: student.checkInDate ? 
                       new Date(student.checkInDate).toLocaleDateString('zh-CN') : '',
          room: student.room,
          building: student.building,
          rawData: student
        }
      })
      
      pagination.total = total
      console.log('宿舍楼搜索完成，显示', studentList.value.length, '名学生')
    }
  } catch (error) {
    console.error('宿舍楼搜索失败:', error)
    ElMessage.error('搜索失败')
    studentList.value = []
    pagination.total = 0
  }
}

const handleReset = () => {
  Object.keys(filterForm).forEach(key => {
    filterForm[key] = ''
  })
  pagination.current = 1
  fetchStudents()
}

const handleAdd = () => {
  dialogTitle.value = '添加学生'
  dialogVisible.value = true
  
  // 重置表单
  Object.keys(studentForm).forEach(key => {
    if (key !== 'gender' && key !== 'status') {
      studentForm[key] = ''
    }
  })
  studentForm.gender = '男'
  studentForm.status = 'IN_SCHOOL'
  availableRooms.value = [] // 清空房间列表
  
  console.log('添加学生，表单重置:', studentForm)
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑学生'
  dialogVisible.value = true
  
  // 复制数据
  Object.assign(studentForm, row)
  
  // 设置 roomId 和 buildingId
  if (row.rawRoom && row.rawRoom.id) {
    studentForm.roomId = row.rawRoom.id
    studentForm.buildingId = row.rawRoom.building?.id || ''
  } else if (row.room && row.room.id) {
    studentForm.roomId = row.room.id
    studentForm.buildingId = row.room.building?.id || ''
  } else if (row.roomId) {
    studentForm.roomId = row.roomId
  }
  
  // 如果status是数字，转换为字符串
  if (row.status === 1 || row.status === '1') {
    studentForm.status = 'IN_SCHOOL'
  } else if (row.status === 0 || row.status === '0') {
    studentForm.status = 'LEFT_SCHOOL'
  }
  
  console.log('编辑时填充的数据:', studentForm)
  
  // 如果选择了宿舍楼，加载房间
  if (studentForm.buildingId) {
    fetchAvailableRooms(studentForm.buildingId, studentForm.roomId)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除学生 ${row.name} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    try {
      await axios.delete(`/api/students/${row.id}`)
      ElMessage.success('删除成功')
      
      // 强制刷新数据
      loading.value = true
      await fetchStudents()
      
      // 如果当前页没有数据，跳转到上一页
      if (studentList.value.length === 0 && pagination.current > 1) {
        pagination.current--
        await fetchStudents()
      }
      
      // 如果当前有选中的宿舍楼，重新获取可用房间列表以更新床位数量
      if (studentForm.buildingId) {
        fetchAvailableRooms(studentForm.buildingId)
      }
      
    } catch (error) {
      ElMessage.error('删除失败')
      console.error('删除学生失败:', error)
    }
  } catch {
    // 用户取消操作
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    // 准备提交数据 - 使用正确的格式
    const submitData = {
      studentId: studentForm.studentId,
      name: studentForm.name,
      gender: studentForm.gender,
      phone: studentForm.phone,
      room: { id: studentForm.roomId }, // 确保是对象
      status: studentForm.status === 'IN_SCHOOL' ? 1 : 0, // 必须是整数
      password: '123456' // 固定密码
    }
    
    console.log('提交的学生数据:', JSON.stringify(submitData, null, 2))
    
    let response
    
    if (studentForm.id) {
      // 编辑学生
      submitData.id = studentForm.id
      
      console.log('发送编辑请求...')
      response = await axios.put(`/api/students/${studentForm.id}`, submitData)
      console.log('编辑响应:', response.data)
      
      if (response.data.success) {
        ElMessage.success('更新成功')
      } else {
        ElMessage.error(response.data.message || '更新失败')
        return
      }
    } else {
      // 添加学生
      console.log('发送添加请求...')
      response = await axios.post('/api/students', submitData)
      console.log('添加响应:', response.data)
      
      if (response.data.success) {
        ElMessage.success('添加成功')
      } else {
        ElMessage.error(response.data.message || '添加失败')
        return
      }
    }
    
    // 关闭对话框
    dialogVisible.value = false
    
    // 强制刷新数据
    console.log('开始刷新数据...')
    loading.value = true
    
    // 等待一小段时间确保后端数据已更新
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // 重新获取数据
    await fetchStudents()
    
    // 重新获取可用房间列表，确保空闲房间数量正确更新
    if (studentForm.buildingId) {
      console.log('重新获取可用房间列表...')
      await fetchAvailableRooms(studentForm.buildingId)
    }
    
    console.log('数据刷新完成，当前列表:', studentList.value)
    
  } catch (error) {
    console.error('保存学生失败:', error)
    console.error('错误详情:', error.response?.data)
    
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else if (error.response?.data?.error) {
      ElMessage.error(error.response.data.error + ': ' + (error.response.data.message || ''))
    } else {
      ElMessage.error('保存失败，请稍后重试')
    }
  }
}

const handleDialogClose = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  availableRooms.value = []
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchStudents()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchStudents()
}

const handleCheckOut = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要为学生 ${row.name} 办理退宿吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    try {
      // 准备退宿数据 - 与编辑功能完全一致的格式
      const checkOutData = {
        id: row.id,
        studentId: row.studentId,
        name: row.name,
        gender: row.gender,
        phone: row.phone,
        room: null, // 清空房间信息
        status: 0, // 设置为离校状态（数字类型）
        password: '123456' // 与编辑功能保持一致，包含密码字段
      }
      
      console.log('退宿提交的数据:', JSON.stringify(checkOutData, null, 2))
      
      const response = await axios.put(`/api/students/${row.id}`, checkOutData)
      console.log('退宿响应:', response.data)
      
      if (response.data.success) {
        ElMessage.success('退宿成功')
        
        // 强制刷新数据
        loading.value = true
        await fetchStudents()
        
        // 如果当前有选中的宿舍楼，重新获取可用房间列表以更新床位数量
        if (studentForm.buildingId) {
          fetchAvailableRooms(studentForm.buildingId)
        }
        
        // 重置表单，确保宿舍楼和房间号输入框清空
        handleDialogClose()
        
      } else {
        ElMessage.error(response.data.message || '退宿失败')
      }
      
    } catch (error) {
      ElMessage.error('退宿失败')
      console.error('退宿失败:', error)
      console.error('错误详情:', error.response?.data)
    }
  } catch {
    // 用户取消操作
  }
}
</script>

<style scoped>
.student-management {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>