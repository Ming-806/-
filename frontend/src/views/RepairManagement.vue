<template>
  <div class="repair-management">
    <div class="page-header">
      <h2>报修管理</h2>
    </div>
    
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="报修单号">
          <el-input
            v-model="filterForm.repairNumber"
            placeholder="请输入报修单号"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="学生姓名">
          <el-input
            v-model="filterForm.studentName"
            placeholder="请输入学生姓名"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="宿舍楼">
          <el-select v-model="filterForm.buildingId" placeholder="请选择宿舍楼" clearable style="width: 200px;">
            <el-option 
              v-for="building in buildings" 
              :key="building.id" 
              :label="building.name" 
              :value="building.id.toString()"
              :formatter="(option) => option.label"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 报修列表 -->
    <el-card>
      <el-table :data="repairList" stripe>
        <el-table-column prop="repairNumber" label="报修单号" width="140" />
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        <el-table-column prop="buildingName" label="宿舍楼" width="100" />
        <el-table-column prop="roomNumber" label="房间号" width="100" />
        <el-table-column prop="repairType" label="报修类型" width="120">
          <template #default="{ row }">
            {{ getRepairTypeText(row.repairType) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="问题描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reportedTime" label="报修时间" width="160" />
        <el-table-column label="处理人" width="100">
          <template #default="{ row }">
            {{ row.processor || extractProcessorFromNotes(row.remark || row.processNotes) || '未分配' }}
          </template>
        </el-table-column>
        <el-table-column prop="processedTime" label="完成时间" width="160" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              size="small" 
              type="primary" 
              @click="handleProcess(row)"
              v-if="row.status === 'PENDING'"
            >
              处理
            </el-button>
            <el-button 
              size="small" 
              type="success" 
              @click="handleComplete(row)"
              v-if="row.status === 'PROCESSING'"
            >
              完成
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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
    

    
    <!-- 查看详情对话框 -->
    <el-dialog
      title="报修详情"
      v-model="detailVisible"
      width="600px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="报修单号">{{ currentRepair?.repairNumber }}</el-descriptions-item>
        <el-descriptions-item label="学生姓名">{{ currentRepair?.studentName }}</el-descriptions-item>
        <el-descriptions-item label="宿舍楼">{{ currentRepair?.buildingName }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ currentRepair?.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="报修类型">{{ getRepairTypeText(currentRepair?.repairType) }}</el-descriptions-item>
        <el-descriptions-item label="问题描述">{{ currentRepair?.description }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">{{ getUrgencyText(currentRepair?.urgency) }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentRepair?.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="报修时间">{{ currentRepair?.reportedTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRepair?.status)">
            {{ getStatusText(currentRepair?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentRepair?.processor || extractProcessorFromNotes(currentRepair?.remark || currentRepair?.processNotes) || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentRepair?.processedTime || '未完成' }}</el-descriptions-item>
        <el-descriptions-item label="处理备注">{{ currentRepair?.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const filterForm = reactive({
  repairNumber: '',
  studentName: '',
  buildingId: '',
  status: ''
})

const repairList = ref([])
const buildings = ref([])

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentRepair = ref(null)

// 获取报修列表
const fetchRepairs = async () => {
  try {
    const response = await axios.get('/api/repairs', {
      params: {
        page: pagination.current,
        size: pagination.size,
        repairNumber: filterForm.repairNumber || undefined,
        studentName: filterForm.studentName || undefined,
        buildingId: filterForm.buildingId || undefined,
        status: filterForm.status || undefined
      }
    })
    
    console.log('API原始数据:', response.data); // 调试信息
    
    // 兼容多种API返回格式
    let dataToProcess = [];
    
    // 格式1: {data: [], success: true} - 主要支持格式
    if (response.data && response.data.success && Array.isArray(response.data.data)) {
      dataToProcess = response.data.data;
      pagination.total = response.data.data.length;
    }
    // 格式2: {items: [], total: 0} - 兼容原逻辑
    else if (response.data && Array.isArray(response.data.items)) {
      dataToProcess = response.data.items;
      pagination.total = response.data.total || response.data.items.length;
    }
    // 格式3: 直接返回数组
    else if (Array.isArray(response.data)) {
      dataToProcess = response.data;
      pagination.total = response.data.length;
    }
    
    // 转换数据格式，适配前端表格
    repairList.value = dataToProcess.map(item => {
      // 根据API实际字段进行转换
      return {
        // 基础字段
        id: item.id,
        
        // 报修单号：如果没有，可以生成或使用其他字段
        repairNumber: item.repairNumber || `R${String(item.id).padStart(5, '0')}`, // 根据id生成或使用现有字段
        
        // 学生姓名：当前API没有，需要显示占位符或从其他接口获取
        studentName: item.studentName || item.userName || '待补充', // 暂时占位
        
        // 宿舍楼：当前API没有
        buildingName: item.buildingName || item.building || '待补充', // 暂时占位
        
        // 房间号：当前API没有
        roomNumber: item.roomNumber || item.room || '待补充', // 暂时占位
        
        // 已有的字段
        repairType: item.repairType || 'OTHER',
        description: item.description || item.title || '', // 使用title作为描述
        status: item.status || 'PENDING',
        reportedTime: item.reportedTime || item.createTime || item.createdAt || '',
        
        // 处理人：当前API没有
        processor: item.processor || item.handler || '待分配',
        
        // 完成时间：当前API没有
        processedTime: item.processedTime || (item.completed ? (item.updateTime || item.updatedAt) : ''),
        
        // 其他可能需要的字段
        title: item.title, // 保留原字段，可能需要用到
        priority: item.priority || 'MEDIUM',
        urgency: item.urgency || item.priority || 'MEDIUM', // 映射到urgency
        
        // 保持原数据
        ...item
      };
    });
    
    console.log('转换后数据:', repairList.value); // 调试信息
  } catch (error) {
    console.error('获取报修列表失败:', error);
    ElMessage.error('获取报修列表失败');
    repairList.value = [];
    pagination.total = 0;
  }
}

// 获取宿舍楼列表
const fetchBuildings = async () => {
  try {
    const response = await axios.get('/api/buildings')
    buildings.value = response.data || []
  } catch (error) {
    console.error('获取宿舍楼列表失败:', error)
    ElMessage.error('获取宿舍楼列表失败')
    buildings.value = []
  }
}

onMounted(() => {
  fetchBuildings()
  fetchRepairs()
})

const getRepairTypeText = (type) => {
  const typeMap = {
    'WATER_ELECTRIC': '水电维修',
    'FURNITURE': '家具维修',
    'AIR_CONDITIONER': '空调维修',
    'NETWORK': '网络维修',
    'OTHER': '其他'
  }
  return typeMap[type] || type
}

const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'PROCESSING': 'primary',
    'COMPLETED': 'success',
    'CANCELLED': 'info'
  }
  return typeMap[status] || 'info'
}

const getUrgencyText = (urgency) => {
  const urgencyMap = {
    'LOW': '低',
    'MEDIUM': '中',
    'HIGH': '高'
  }
  return urgencyMap[urgency] || urgency
}

// 从处理备注中提取处理人信息
const extractProcessorFromNotes = (notes) => {
  // 首先检查是否有直接的处理人信息
  if (!notes) return null;
  
  // 查找以"处理人: "开头的行
  const lines = notes.split('\n');
  for (const line of lines) {
    const trimmedLine = line.trim();
    if (trimmedLine.startsWith('处理人: ')) {
      return trimmedLine.substring('处理人: '.length).trim();
    }
  }
  
  // 检查是否notes本身就是处理人名称（简单处理）
  // 如果notes不是null且不为空，并且不包含换行符，可能就是处理人名称
  if (typeof notes === 'string' && notes.trim() !== '' && !notes.includes('\n')) {
    // 检查是否已经是格式正确的处理人
    if (notes.length <= 20 && !notes.includes(':')) {
      return notes.trim();
    }
  }
  
  return null;
}

const handleSearch = () => {
  pagination.current = 1
  fetchRepairs()
}

const handleReset = () => {
  Object.keys(filterForm).forEach(key => {
    filterForm[key] = ''
  })
}



const handleView = (row) => {
  currentRepair.value = row
  detailVisible.value = true
}

const handleProcess = async (row) => {
  try {
    await ElMessageBox.prompt('请输入处理人姓名', '处理报修', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入处理人姓名',
      inputValue: '管理员'
    }).then(async ({ value }) => {
      const requestBody = { handler: value };
      await axios.put(`/api/repairs/${row.id}/process`, requestBody)
      ElMessage.success('已开始处理')
      fetchRepairs() // 重新加载列表
    })
  } catch (error) {
    if (error !== 'cancel') {
      console.error('处理报修失败:', error)
      ElMessage.error('处理失败，请稍后重试')
    }
  }
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.prompt('请输入处理备注', '完成报修', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入处理备注'
    }).then(async ({ value }) => {
      const requestBody = { remark: value };
      await axios.put(`/api/repairs/${row.id}/complete`, requestBody)
      ElMessage.success('报修已完成')
      fetchRepairs() // 重新加载列表
    })
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成报修失败:', error)
      ElMessage.error('操作失败，请稍后重试')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除报修单 ${row.repairNumber} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`/api/repairs/${row.id}`)
    ElMessage.success('删除成功')
    fetchRepairs() // 重新加载列表
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除报修单失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}



const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchRepairs()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchRepairs()
}
</script>

<style scoped>
.repair-management {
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