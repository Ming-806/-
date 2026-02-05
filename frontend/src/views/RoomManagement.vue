<template>
  <div class="room-management">
    <div class="page-header">
      <h2>房间管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加房间
      </el-button>
    </div>
    
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <!-- 移除宿舍楼选择字段 -->
        
        <el-form-item label="房间号">
          <el-input
            v-model="filterForm.roomNumber"
            placeholder="请输入房间号"
            clearable
          />
        </el-form-item>
        
        <!-- 添加楼层筛选字段 -->
        <el-form-item label="楼层">
          <el-input
            v-model="filterForm.floor"
            placeholder="请输入楼层"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="房间类型">
          <el-select v-model="filterForm.type" placeholder="请选择房间类型" clearable style="width: 200px;">
            <el-option label="单人间" value="SINGLE" :formatter="(option) => option.label" />
            <el-option label="双人间" value="DOUBLE" :formatter="(option) => option.label" />
            <el-option label="四人间" value="FOUR_PERSON" :formatter="(option) => option.label" />
            <el-option label="六人间" value="SIX_PERSON" :formatter="(option) => option.label" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable style="width: 200px;">
            <el-option label="空闲" value="EMPTY" :formatter="(option) => option.label" />
            <el-option label="已满" value="FULL" :formatter="(option) => option.label" />
            <el-option label="维修中" value="MAINTENANCE" :formatter="(option) => option.label" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 房间列表 -->
    <el-card>
      <el-table :data="roomList" stripe>
        <el-table-column prop="buildingName" label="宿舍楼" width="120">
          <template #default="{ row }">
            <span :class="row.buildingName === '未知' ? 'unknown-building' : ''">
              {{ row.buildingName }}
              <el-tooltip v-if="row.buildingName === '未知'" content="该房间未关联到任何宿舍楼" placement="top">
                <el-icon class="unknown-icon"><HelpFilled /></el-icon>
              </el-tooltip>
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column prop="roomNumber" label="房间号" width="100" />
        <el-table-column prop="type" label="房间类型" width="100">
          <template #default="{ row }">
            {{ getRoomTypeText(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="容量" width="80" />
        <el-table-column prop="currentOccupancy" label="当前人数" width="100" />
        <el-table-column prop="price" label="价格(元/月)" width="120" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
            <el-button size="small" type="primary" @click="showStudents(row)">查看学生</el-button>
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
    
    <!-- 更新添加/编辑对话框的模板 -->
    <!-- 添加/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        :model="roomForm"
        :rules="rules"
        ref="formRef"
        label-width="100px"
      >
        <!-- 添加宿舍楼选择字段 -->
        <el-form-item label="宿舍楼" prop="buildingId">
          <el-select v-model="roomForm.buildingId" placeholder="请选择宿舍楼" @change="handleBuildingChange">
            <el-option 
              v-for="building in buildings" 
              :key="building.id" 
              :label="building.buildingName" 
              :value="building.id.toString()" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="roomForm.roomNumber" placeholder="请输入房间号" />
        </el-form-item>
        
        <!-- 添加楼层字段 -->
        <el-form-item label="楼层" prop="floor">
          <el-input-number
            v-model="roomForm.floor"
            :min="1"
            :max="maxFloor"
            controls-position="right"
          />
        </el-form-item>
        
        <el-form-item label="房间类型" prop="type">
          <el-select v-model="roomForm.type" placeholder="请选择房间类型">
            <el-option label="单人间" value="SINGLE" />
            <el-option label="双人间" value="DOUBLE" />
            <el-option label="四人间" value="FOUR_PERSON" />
            <el-option label="六人间" value="SIX_PERSON" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="容量" prop="capacity">
          <el-input-number
            v-model="roomForm.capacity"
            :min="1"
            :max="10"
            controls-position="right"
          />
        </el-form-item>
        
        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="roomForm.price"
            :min="0"
            :precision="2"
            controls-position="right"
          />
          <span style="margin-left: 8px">元/月</span>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roomForm.status">
            <el-radio label="EMPTY">空闲</el-radio>
            <el-radio label="FULL">已满</el-radio>
            <el-radio label="MAINTENANCE">维修中</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="roomForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入房间描述"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 学生列表对话框 -->
    <el-dialog
      :title="studentDialogTitle"
      v-model="studentDialogVisible"
      width="700px"
    >
      <div v-if="roomStudents.length === 0" class="empty-students">
        <el-empty description="暂无入住学生" />
      </div>
      <el-table v-else :data="roomStudents" stripe style="width: 100%">
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === 'MALE' ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="120" />
        <!-- 删除邮箱列 -->
        <el-table-column prop="checkInDate" label="入住日期" width="120" />
      </el-table>
      
      <template #footer>
        <el-button @click="studentDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
// 在import部分添加HelpFilled图标和watch
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, HelpFilled } from '@element-plus/icons-vue'
import axios from 'axios'

// 响应式数据
const filterForm = reactive({
// 移除buildingId字段，因为房间数据中不再有这个字段
roomNumber: '',
type: '',
status: '',
floor: '' // 添加楼层筛选字段
})

// 修改handleSearch函数以适应新的数据结构
const handleSearch = () => {
pagination.current = 1

// 本地过滤逻辑，因为API不支持基于buildingId的筛选
fetchRooms().then(() => {
// 基于筛选条件在前端进行过滤
let filteredRooms = [...roomList.value]

// 按房间号筛选
if (filterForm.roomNumber) {
filteredRooms = filteredRooms.filter(room => 
room.roomNumber && room.roomNumber.toLowerCase().includes(filterForm.roomNumber.toLowerCase())
)
}

// 按房间类型筛选
if (filterForm.type) {
filteredRooms = filteredRooms.filter(room => 
room.type === filterForm.type
)
}

// 按状态筛选
if (filterForm.status) {
filteredRooms = filteredRooms.filter(room => 
room.status === filterForm.status
)
}

// 按楼层筛选
if (filterForm.floor) {
const targetFloor = parseInt(filterForm.floor)
if (!isNaN(targetFloor)) {
filteredRooms = filteredRooms.filter(room => 
room.floor === targetFloor
)
}
}

// 更新显示的房间列表
roomList.value = filteredRooms
pagination.total = filteredRooms.length
})
}

// 更新handleReset函数
const handleReset = () => {
Object.keys(filterForm).forEach(key => {
filterForm[key] = ''
})
// 重置时重新加载所有数据
fetchRooms()
}

// 修改房间表单定义
const roomForm = reactive({
  id: '',
  buildingId: '', // 必须添加这个字段
  roomNumber: '',
  floor: 1,
  type: 'DOUBLE',
  capacity: 4,
  price: 800,
  status: 'EMPTY',
  description: ''
})

// 最大楼层数，根据选择的宿舍楼动态变化
const maxFloor = ref(20)

// 修改表单验证规则
const rules = {
  buildingId: [{ required: true, message: '请选择宿舍楼', trigger: 'change' }], // 添加验证
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }], // 添加楼层验证规则
  type: [{ required: true, message: '请选择房间类型', trigger: 'change' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const roomList = ref([])
const buildings = ref([])
// 添加学生列表相关变量定义
const roomStudents = ref([])
const studentDialogVisible = ref(false)
const studentDialogTitle = ref('')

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
    console.log('开始获取宿舍楼数据...')
    const response = await axios.get('/api/buildings')
    console.log('宿舍楼API响应:', response.data)
    
    // 同样需要检查宿舍楼API的结构
    // 如果是 {data: [], success: true} 结构
    buildings.value = response.data.data || response.data || []
    
    console.log('宿舍楼列表:', buildings.value)
    
  } catch (error) {
    console.error('获取宿舍楼列表失败:', error)
    ElMessage.error('获取宿舍楼列表失败')
    buildings.value = []
  }
}

// 获取房间列表
const fetchRooms = async () => {
  try {
    console.log('开始获取房间数据...')
    const response = await axios.get('/api/rooms')
    console.log('API响应:', response.data)
    
    // 根据API实际结构：{data: [], success: boolean}
    const rawRooms = response.data.data || []
    console.log('原始房间数据:', rawRooms)
    console.log('数据长度:', rawRooms.length)
    
    if (rawRooms.length > 0) {
      console.log('第一条数据字段:', Object.keys(rawRooms[0]))
      console.log('第一条数据值:', rawRooms[0])
    }
    
    // 后端状态映射（根据后端实际定义）
    const statusReverseMap = {
  1: 'EMPTY',  // 1 = 空闲
  2: 'FULL',   // 2 = 已满
  3: 'MAINTENANCE'  // 3 = 维修中
};
    
    // 创建buildingId到buildingName的映射
    const buildingMap = {
      // 默认添加一些常见ID，如果API返回的是字符串ID
      '1': '男生宿舍楼1',
      '2': '男生宿舍楼2',
      '3': '女生宿舍楼1',
      '4': '女生宿舍楼2'
    };
    
    // 修复映射逻辑，移除错误的中间映射
    // 从buildings数组中更新映射
    if (buildings.value && buildings.value.length > 0) {
      buildings.value.forEach(building => {
        if (building && building.id !== undefined && building.buildingName) {
          buildingMap[building.id.toString()] = building.buildingName;
          console.log(`添加映射: ${building.id} -> ${building.buildingName}`);
        }
      });
    }
    console.log('最终的building映射表:', buildingMap);
    
    // 映射字段 - 根据API返回的实际字段名调整
    roomList.value = rawRooms.map(room => {
      console.log('处理房间 - building字段:', room.building)
      
      // 转换后端数字状态为前端字符串状态
      let statusStr = statusReverseMap[room.status] || 'EMPTY';
      
      // 获取building信息
      let buildingId = null;
      let buildingName = '未知';
      
      // 从room.building对象中获取
      if (room.building && typeof room.building === 'object') {
        buildingId = room.building.id;
        buildingName = room.building.buildingName || '未知';
        console.log(`从building对象获取: id=${buildingId}, name=${buildingName}`);
      }
      // 备用：如果API返回buildingId
      else if (room.buildingId !== undefined) {
        buildingId = room.buildingId;
        if (buildingId !== null) {
          buildingName = buildingMap[buildingId.toString()] || '未知';
        }
        console.log(`从buildingId获取: id=${buildingId}, name=${buildingName}`);
      }
      // 备用：如果API返回building_id
      else if (room.building_id !== undefined) {
        buildingId = room.building_id;
        if (buildingId !== null) {
          buildingName = buildingMap[buildingId.toString()] || '未知';
        }
        console.log(`从building_id获取: id=${buildingId}, name=${buildingName}`);
      }
      
      // 计算当前入住人数和容量
      const currentOccupancy = room.currentOccupancy || 0;
      const capacity = room.capacity || 0;
      
      // 根据入住人数自动调整状态
      // 当入住人数大于等于容量时，自动设置为已满状态
      // 当入住人数小于容量且当前状态是已满时，自动调整为空闲状态
      // 只有非维修中的房间才进行自动状态调整
      if (statusStr !== 'MAINTENANCE') {
        if (currentOccupancy >= capacity && capacity > 0) {
          statusStr = 'FULL';
          console.log(`房间${room.roomNumber}自动设置为已满状态：入住${currentOccupancy}人，容量${capacity}人`);
        } else if (currentOccupancy < capacity && statusStr === 'FULL') {
          statusStr = 'EMPTY';
          console.log(`房间${room.roomNumber}自动设置为空闲状态：入住${currentOccupancy}人，容量${capacity}人`);
        }
      }
      
      // 判断是否有床位可用
      const full = room.full || (currentOccupancy >= capacity);
      const availableBeds = room.availableBeds || (capacity - currentOccupancy);
      
      return {
        id: room.id,
        buildingId: buildingId,
        buildingName: buildingName,
        roomNumber: room.roomNumber || room.room_number,
        floor: room.floor || 1,
        type: room.roomType || room.type,
        capacity: capacity,
        currentOccupancy: currentOccupancy,
        availableBeds: availableBeds,
        full: full,
        price: room.price || 0,
        status: statusStr,
        description: room.description || '',
        rawData: room
      }
    });
    
    console.log('处理后的房间列表:', roomList.value)
    pagination.total = roomList.value.length
    
  } catch (error) {
    console.error('获取房间列表失败:', error)
    console.error('错误响应:', error.response)
    ElMessage.error('获取房间列表失败')
    roomList.value = []
    pagination.total = 0
  }
}

onMounted(() => {
  fetchBuildings()
  fetchRooms()
})

const getRoomTypeText = (type) => {
  return roomTypeMap[type] || type
}

// 房间类型映射 - 直接定义，不需要在setup函数内
const roomTypeMap = {
  'SINGLE': '单人间',
  'DOUBLE': '双人间',
  'FOUR_PERSON': '四人间',
  'SIX_PERSON': '六人间'
};

// 房间类型配置 - 定义每种房间类型对应的默认容量和价格
const roomTypeConfig = {
  'SINGLE': { capacity: 1, price: 4800 },
  'DOUBLE': { capacity: 2, price: 3800 },
  'FOUR_PERSON': { capacity: 4, price: 3000 },
  'SIX_PERSON': { capacity: 6, price: 2000 }
};

// 监听房间类型变化，自动更新容量和价格
watch(() => roomForm.type, (newType) => {
  if (roomTypeConfig[newType]) {
    const config = roomTypeConfig[newType];
    roomForm.capacity = config.capacity;
    roomForm.price = config.price;
    console.log(`房间类型变更为${roomTypeMap[newType]}，自动更新容量为${config.capacity}，价格为${config.price}元/月`);
  }
});

// 获取剩余床位数量
const remainingStudents = (row) => {
  if (!row || typeof row.capacity !== 'number' || typeof row.currentOccupancy !== 'number') {
    return 0;
  }
  return row.capacity - row.currentOccupancy;
}

const getStatusText = (status) => {
  const statusMap = {
    'EMPTY': '空闲',
    'FULL': '已满',
    'MAINTENANCE': '维修中'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    'EMPTY': 'success',
    'FULL': 'info',
    'MAINTENANCE': 'warning'
  }
  return typeMap[status] || 'info'
}

// 确保searchParams变量定义
const searchParams = reactive({})

// 处理宿舍楼选择变化
const handleBuildingChange = (buildingId) => {
  if (!buildingId) {
    maxFloor.value = 20
    return
  }
  
  // 查找选中的宿舍楼
  const selectedBuilding = buildings.value.find(building => building.id.toString() === buildingId)
  if (selectedBuilding) {
    // 获取该宿舍楼的楼层数
    const buildingFloors = selectedBuilding.totalFloors || selectedBuilding.floors || 6
    maxFloor.value = buildingFloors
    console.log(`选择了宿舍楼${selectedBuilding.buildingName}，楼层数为${buildingFloors}`)
    
    // 如果当前楼层超过了最大楼层数，调整为最大楼层数
    if (roomForm.floor > maxFloor.value) {
      roomForm.floor = maxFloor.value
    }
  } else {
    maxFloor.value = 20
  }
}

// 显示房间内的学生信息
const showStudents = async (row) => {
  studentDialogTitle.value = `房间 ${row.roomNumber} 的入住学生`
  console.log('显示学生信息', { row });
  
  try {
    // 确保roomId有效
    if (!row || !row.id || (typeof row.id !== 'string' && typeof row.id !== 'number')) {
      console.error('无效的房间信息或ID:', { row, rowId: row?.id });
      ElMessage.error('获取学生列表失败：房间信息无效');
      studentDialogVisible.value = true;
      roomStudents.value = [];
      return;
    }
    
    studentDialogVisible.value = true
    const apiUrl = `/api/rooms/${row.id}/students`;
    console.log('准备调用学生API:', apiUrl);
    
    // 获取房间学生信息
    const response = await axios.get(apiUrl);
    console.log('学生API响应状态:', response.status);
    console.log('获取到的学生数据完整响应:', JSON.stringify(response.data, null, 2));
    
    // 检查响应数据格式
    if (Array.isArray(response.data)) {
      console.log('直接返回学生数组，共', response.data.length, '名学生');
      roomStudents.value = response.data;
    } else if (response.data && Array.isArray(response.data.data)) {
      console.log('返回data字段包含学生数组，共', response.data.data.length, '名学生');
      roomStudents.value = response.data.data;
    } else if (response.data && response.data.room && Array.isArray(response.data.room.students)) {
      console.log('返回room.students包含学生数组，共', response.data.room.students.length, '名学生');
      roomStudents.value = response.data.room.students;
    } else {
      console.warn('未知的数据格式:', typeof response.data, Object.keys(response.data || {}));
      // 尝试从原始端点获取
      await fetchRoomDetail(row.id);
    }
    
    // 重新获取房间列表，确保房间状态正确更新
    // 延迟执行以确保对话框已经完全打开
    setTimeout(() => {
      fetchRooms();
    }, 500);
  } catch (error) {
    console.error('获取房间学生信息失败:', error.message);
    console.error('错误详情:', error.response?.data, error.config);
    ElMessage.error(`获取学生信息失败：${error.message}`);
    // 调用备选方案：通过获取房间详情来获取学生信息
    fetchRoomDetail(row.id);
  }
};

// 备选方案：通过获取房间详情来获取学生信息
const fetchRoomDetail = async (roomId) => {
  console.log('尝试通过获取房间详情来获取学生信息，房间ID:', roomId);
  try {
    const detailResponse = await axios.get(`/api/rooms/${roomId}`);
    console.log('房间详情API响应:', detailResponse.status);
    console.log('获取到的房间详情:', JSON.stringify(detailResponse.data, null, 2));
    
    const roomData = detailResponse.data.data || {};
    if (roomData.students && Array.isArray(roomData.students)) {
      roomStudents.value = roomData.students;
      console.log('从房间详情中获取到学生信息，共', roomStudents.value.length, '名学生');
    } else {
      console.warn('房间详情中未找到学生信息或格式不符');
      ElMessage.warning('未获取到学生数据');
      roomStudents.value = [];
    }
  } catch (error) {
    console.error('获取房间详情失败:', error.message);
    console.error('错误详情:', error.response?.data);
    roomStudents.value = [];
  }
};

// 修改handleAdd函数
const handleAdd = () => {
  dialogTitle.value = '添加房间'
  dialogVisible.value = true
  Object.keys(roomForm).forEach(key => {
    if (key !== 'type' && key !== 'capacity' && key !== 'price' && key !== 'status' && key !== 'floor') {
      roomForm[key] = ''
    }
  })
  roomForm.type = 'DOUBLE'
  roomForm.capacity = 2
  roomForm.price = 3800
  roomForm.status = 'EMPTY'
  roomForm.floor = 1 // 设置默认楼层
}

// 修改handleEdit函数，忽略不存在的buildingId属性
const handleEdit = (row) => {
  dialogTitle.value = '编辑房间'
  dialogVisible.value = true
  
  // 复制数据
  Object.assign(roomForm, row)
  
  // 设置buildingId（关键修改！）
  if (row.buildingId) {
    roomForm.buildingId = row.buildingId.toString()
  } else if (row.building && row.building.id) {
    // 如果后端返回的是building对象
    roomForm.buildingId = row.building.id.toString()
  } else {
    // 默认值
    roomForm.buildingId = '1'
  }
  
  // 确保floor字段存在
  if (!roomForm.floor) {
    roomForm.floor = 1
  }
  
  // 设置最大楼层数
  handleBuildingChange(roomForm.buildingId)
  
  // 检查房间是否已满，如果已满则自动设置状态为已满
  if (row.full || (row.currentOccupancy >= row.capacity)) {
    roomForm.status = 'FULL'
    console.log('房间人满，自动设置状态为已满')
  }
  
  console.log('编辑时填充的数据:', roomForm)
}

// 修改handleDelete函数中的提示信息
const handleDelete = async (row) => {
  try {
    // 修改确认消息，移除buildingName
    await ElMessageBox.confirm(`确定要删除房间 ${row.roomNumber} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`/api/rooms/${row.id}`)
    ElMessage.success('删除成功')
    fetchRooms() // 重新加载房间列表
    fetchBuildings() // 重新加载宿舍楼数据，更新空房间数量
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除房间失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}

// 修改handleSubmit函数，确保发送的数据符合API需求
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    // 准备building对象（关键修改！）
    const buildingObj = {
      id: parseInt(roomForm.buildingId) || 1  // 确保是数字
    }
    
    // 准备要提交的数据
    const submitData = {
      building: buildingObj,  // 使用building对象而不是buildingId字段
      roomNumber: roomForm.roomNumber,
      floor: parseInt(roomForm.floor) || 1,
      roomType: roomForm.type,  // 注意：后端字段名是roomType，不是type
      capacity: parseInt(roomForm.capacity) || 4,
      status: roomForm.status === 'EMPTY' ? 1 :  // 转换为数字
              roomForm.status === 'FULL' ? 2 : 3,
      description: roomForm.description || ''
    }
    
    // 可选：如果有price字段
    if (roomForm.price) {
      submitData.price = parseFloat(roomForm.price) || 0
    }
    
    console.log('提交的数据:', JSON.stringify(submitData, null, 2))
    
    if (roomForm.id) {
      // 编辑时需要包含id
      submitData.id = roomForm.id
      await axios.put(`/api/rooms/${roomForm.id}`, submitData)
      ElMessage.success('编辑成功')
    } else {
      await axios.post('/api/rooms', submitData)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    fetchRooms()
    
    // 额外延迟刷新一次，确保数据完全同步，特别是房间状态
    setTimeout(() => {
      fetchRooms();
      fetchBuildings(); // 重新加载宿舍楼数据，更新空房间数量
    }, 1000);
  } catch (error) {
    console.error('保存房间失败:', error)
    console.error('错误详情:', error.response?.data)
    
    if (error.response && error.response.data && error.response.data.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('保存失败，请稍后重试')
    }
  }
}

const handleDialogClose = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchRooms()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchRooms()
}
</script>

// 在样式部分添加未知宿舍楼的样式
<style scoped>
.room-management {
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

/* 未知宿舍楼的样式 */
.unknown-building {
  color: #909399;
  font-style: italic;
}

.unknown-icon {
  margin-left: 4px;
  font-size: 14px;
  cursor: help;
}
</style>