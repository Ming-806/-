<template>
  <div class="building-management">
    <div class="page-header">
      <h2>宿舍楼管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加宿舍楼
      </el-button>
    </div>
    
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="宿舍楼名称">
          <el-input
            v-model="filterForm.name"
            placeholder="请输入宿舍楼名称"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="类型">
          <el-select v-model="filterForm.type" placeholder="请选择类型" clearable style="width: 200px;">
            <el-option label="男生宿舍" value="MALE" :formatter="(option) => option.label" />
            <el-option label="女生宿舍" value="FEMALE" :formatter="(option) => option.label" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 宿舍楼列表 -->
    <el-card>
      <el-table :data="buildingList" stripe>
        <el-table-column prop="buildingName" label="宿舍楼名称" width="150" />
        <el-table-column prop="buildingType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.buildingType)">
              {{ getTypeText(row.buildingType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalFloors" label="楼层数" width="100" />
        <el-table-column prop="totalRooms" label="房间总数" width="100" />
        <el-table-column prop="occupiedRooms" label="已入住房间" width="120" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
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
    
    <!-- 添加/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        :model="buildingForm"
        :rules="rules"
        ref="formRef"
        label-width="100px"
      >
        <el-form-item label="宿舍楼名称" prop="name">
          <el-input v-model="buildingForm.name" placeholder="请输入宿舍楼名称" />
        </el-form-item>
        
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="buildingForm.type">
            <el-radio label="MALE">男生宿舍</el-radio>
            <el-radio label="FEMALE">女生宿舍</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="楼层数" prop="floors">
          <el-input-number
            v-model="buildingForm.floors"
            :min="1"
            :max="20"
            controls-position="right"
          />
        </el-form-item>
        
        <el-form-item label="房间总数" prop="totalRooms">
          <el-input-number
            v-model="buildingForm.totalRooms"
            :min="1"
            :max="1000"
            controls-position="right"
          />
        </el-form-item>
        

        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="buildingForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入宿舍楼描述"
          />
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
  name: '',
  type: ''
})

const buildingForm = reactive({
  id: '',
  name: '',
  type: 'MALE',
  floors: 6,
  totalRooms: 100,

  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入宿舍楼名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  floors: [{ required: true, message: '请输入楼层数', trigger: 'blur' }],
  totalRooms: [{ required: true, message: '请输入房间总数', trigger: 'blur' }],

}

const buildingList = ref([])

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
    console.log('🔍 获取宿舍楼数据，筛选条件:', filterForm)
    
    // 1. 先获取所有数据
    const response = await axios.get('/api/buildings')
    const apiData = response.data
    const allBuildings = apiData.data || apiData || []
    
    console.log('获取到所有宿舍楼数据:', allBuildings.length)
    
    // 2. 前端筛选逻辑
    let filteredBuildings = [...allBuildings]
    
    // 按名称筛选（模糊匹配）
    if (filterForm.name && filterForm.name.trim()) {
      const searchName = filterForm.name.trim().toLowerCase()
      filteredBuildings = filteredBuildings.filter(building => {
        const buildingName = (building.buildingName || '').toLowerCase()
        return buildingName.includes(searchName)
      })
      console.log('按名称筛选后:', filteredBuildings.length)
    }
    
    // 按类型筛选（精确匹配）
    if (filterForm.type && filterForm.type.trim()) {
      filteredBuildings = filteredBuildings.filter(building => 
        building.buildingType === filterForm.type
      )
      console.log('按类型筛选后:', filteredBuildings.length)
    }
    
    // 3. 数据映射
    buildingList.value = filteredBuildings.map(item => {
      return {
        id: item.id,
        buildingName: item.buildingName,
        name: item.buildingName, // 用于编辑表单
        buildingType: item.buildingType,
        type: item.buildingType, // 用于编辑表单
        totalFloors: item.totalFloors,
        floors: item.totalFloors, // 用于编辑表单
        totalRooms: item.totalRooms,
        description: item.description,
        status: item.status,
        address: item.address || '',
        occupiedRooms: item.occupiedRooms || 0
      }
    })
    
    // 4. 更新分页总数
    pagination.total = filteredBuildings.length
    console.log('✅ 筛选完成，显示', buildingList.value.length, '条数据')
    
  } catch (error) {
    console.error('❌ 获取宿舍楼列表失败:', error)
    ElMessage.error('获取宿舍楼列表失败')
    buildingList.value = []
    pagination.total = 0
  }
}

onMounted(() => {
  fetchBuildings()
})

const getTypeText = (type) => {
  const typeMap = {
    'MALE': '男生宿舍',
    'FEMALE': '女生宿舍'
  }
  return typeMap[type] || type
}

const getTypeTagType = (type) => {
  const typeMap = {
    'MALE': 'primary',
    'FEMALE': 'success'
  }
  return typeMap[type] || 'info'
}

const handleSearch = () => {
  pagination.current = 1
  fetchBuildings()
}

const handleReset = () => {
  Object.keys(filterForm).forEach(key => {
    filterForm[key] = ''
  })
  // 重置后重新加载数据
  fetchBuildings()
}

const handleAdd = () => {
  dialogTitle.value = '添加宿舍楼'
  dialogVisible.value = true
  Object.keys(buildingForm).forEach(key => {
    if (key !== 'type' && key !== 'floors' && key !== 'totalRooms') {
      buildingForm[key] = ''
    }
  })
  buildingForm.type = 'MALE'
  buildingForm.floors = 6
  buildingForm.totalRooms = 100
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑宿舍楼'
  dialogVisible.value = true
  
  // 重要：使用正确的字段映射
  buildingForm.id = row.id
  buildingForm.name = row.buildingName || ''      // 从 buildingName 获取
  buildingForm.type = row.buildingType || 'MALE'  // 从 buildingType 获取
  buildingForm.floors = row.totalFloors || 6      // 从 totalFloors 获取
  buildingForm.totalRooms = row.totalRooms || 100

  buildingForm.description = row.description || ''
  
  console.log('编辑时填充的数据:', buildingForm)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除宿舍楼 ${row.name} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`/api/buildings/${row.id}`)
    ElMessage.success('删除成功')
    fetchBuildings() // 重新加载列表
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除宿舍楼失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    // 构建正确格式的请求数据
    // 表单中的字段名和API期望的字段名需要一一对应
    const requestData = {
      // 保持id一致，不需要映射
      id: buildingForm.id,
      // 重要：字段名映射
      buildingName: buildingForm.name,      // name -> buildingName
      buildingType: buildingForm.type,      // type -> buildingType
      totalFloors: buildingForm.floors,     // floors -> totalFloors
      totalRooms: buildingForm.totalRooms,
  
      description: buildingForm.description
    }
    
    console.log('提交数据:', requestData)
    
    if (buildingForm.id) {
      // 编辑
      await axios.put(`/api/buildings/${buildingForm.id}`, requestData)
      ElMessage.success('编辑成功')
    } else {
      // 添加
      await axios.post('/api/buildings', requestData)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    fetchBuildings() // 重新加载列表
  } catch (error) {
    console.error('保存宿舍楼失败:', error)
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
  fetchBuildings()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchBuildings()
}
</script>

<style scoped>
.building-management {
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