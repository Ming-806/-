<template>
  <div class="repair-records-container">
    <!-- 报修记录 -->
    <el-card class="repair-records-card">
      <template #header>
        <div class="card-header">
          <span>我的报修记录</span>
        </div>
      </template>
      
      <el-table :data="repairRecords" style="width: 100%">
        <el-table-column prop="id" label="报修单号" width="100" />
        <el-table-column prop="title" label="报修标题" width="200" />
        <el-table-column prop="description" label="问题描述" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getRepairStatusTag(row.status)">
              {{ getRepairStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewRepairDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 报修详情对话框 -->
    <el-dialog
      title="报修详情"
      v-model="detailVisible"
      width="600px"
    >
      <el-descriptions :column="1" border v-if="currentRepair">
        <el-descriptions-item label="报修单号">{{ currentRepair.id }}</el-descriptions-item>
        <el-descriptions-item label="报修标题">{{ currentRepair.title }}</el-descriptions-item>
        <el-descriptions-item label="问题描述">{{ currentRepair.description }}</el-descriptions-item>
        <el-descriptions-item label="报修类型">{{ currentRepair.repairType }}</el-descriptions-item>
        <el-descriptions-item label="优先级">{{ currentRepair.priority }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentRepair.createTime || currentRepair.reportedTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getRepairStatusTag(currentRepair.status)">
            {{ getRepairStatusText(currentRepair.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentRepair.processorName || extractProcessorFromNotes(currentRepair.processNotes) || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ currentRepair.processedTime || '未处理' }}</el-descriptions-item>
        <el-descriptions-item label="处理备注">{{ currentRepair.processNotes || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const authStore = useAuthStore()

// 从auth store获取当前用户信息
const currentUser = computed(() => authStore.user)

// 报修记录
const repairRecords = ref([])

// 当前查看的报修详情
const currentRepair = ref(null)

// 详情对话框显示状态
const detailVisible = ref(false)

// 获取报修状态标签类型
const getRepairStatusTag = (status) => {
  // 转换为大写以匹配后端格式
  const normalizedStatus = (status || '').toUpperCase();
  const statusMap = {
    'PENDING': 'info',
    'PROCESSING': 'warning',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return statusMap[normalizedStatus] || 'info'
}

// 获取报修状态文本
const getRepairStatusText = (status) => {
  // 转换为大写以匹配后端格式
  const normalizedStatus = (status || '').toUpperCase();
  const statusMap = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[normalizedStatus] || '未知'
}

// 从处理备注中提取处理人信息
const extractProcessorFromNotes = (processNotes) => {
  if (!processNotes) return null;
  // 查找以"处理人: "开头的行
  const lines = processNotes.split('\n');
  for (const line of lines) {
    if (line.trim().startsWith('处理人: ')) {
      return line.trim().substring('处理人: '.length).trim();
    }
  }
  return null;
};

// 查看报修详情
const viewRepairDetail = async (repair) => {
  try {
    // 从后端获取详细信息
    const response = await axios.get(`/api/repairs/${repair.id}`)
    if (response.data && response.data.success) {
      currentRepair.value = response.data.data
      detailVisible.value = true
    } else {
      ElMessage.error('获取报修详情失败')
    }
  } catch (error) {
    console.error('查看报修详情失败:', error)
    ElMessage.error('查看报修详情失败')
  }
}

// 获取报修记录
const fetchRepairRecords = async () => {
  if (!currentUser.value || !currentUser.value.id) {
    ElMessage.warning('未获取到用户信息')
    repairRecords.value = []
    return
  }
  
  try {
    // 使用后端实际存在的接口获取学生的报修记录
    const response = await axios.get(`/api/repairs/student/${currentUser.value.id}`)
    repairRecords.value = response.data.data || []
  } catch (error) {
    console.error('获取报修记录失败:', error)
    ElMessage.error('获取报修记录失败')
    repairRecords.value = []
  }
}

// 跳转到报修页面
const goToRepair = () => {
  router.push('/repairs')
}

onMounted(async () => {
  // 确保从localStorage初始化auth状态
  authStore.initFromStorage()
  
  await fetchRepairRecords()
})
</script>

<style scoped>
.repair-records-container {
  padding: 20px;
}

.repair-records-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>