<template>
  <div class="dashboard">
    <h2>系统概览</h2>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon student-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalStudents.toLocaleString() }}</div>
            <div class="stat-label">学生总数</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon room-icon">
            <el-icon><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalRooms }}</div>
            <div class="stat-label">房间总数</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon building-icon">
            <el-icon><School /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalBuildings }}</div>
            <div class="stat-label">宿舍楼总数</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon repair-icon">
            <el-icon><Tools /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.pendingRepairs }}</div>
            <div class="stat-label">待处理报修</div>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-grid">
      <el-card class="chart-card">
        <template #header>
          <span>学生分布统计</span>
        </template>
        <v-chart 
          class="chart"
          :option="{
            title: {
              left: 'center'
            },
            tooltip: {
              trigger: 'item',
              formatter: '{a} <br/>{b}: {c} ({d}%)'
            },
            legend: {
              bottom: 10,
              left: 'center'
            },
            series: [
              {
                name: '学生性别分布',
                type: 'pie',
                radius: ['40%', '70%'],
                avoidLabelOverlap: false,
                itemStyle: {
                  borderRadius: 10,
                  borderColor: '#fff',
                  borderWidth: 2
                },
                label: {
                  show: false,
                  position: 'center'
                },
                emphasis: {
                  label: {
                    show: true,
                    fontSize: '18',
                    fontWeight: 'bold'
                  }
                },
                labelLine: {
                  show: false
                },
                data: studentDistributionData.pieData
              }
            ]
          }"
        />
      </el-card>
      
      <el-card class="chart-card">
        <template #header>
          <span>房间使用情况</span>
        </template>
        <v-chart 
          class="chart"
          :option="{
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              }
            },
            legend: {
              data: ['已使用房间', '总房间数']
            },
            grid: {
              left: '3%',
              right: '4%',
              bottom: '3%',
              containLabel: true
            },
            xAxis: {
              type: 'category',
              data: roomUsageData.buildingNames
            },
            yAxis: {
              type: 'value'
            },
            series: [
              {
                name: '已使用房间',
                type: 'bar',
                stack: 'total',
                emphasis: {
                  focus: 'series'
                },
                data: roomUsageData.occupiedRooms,
                itemStyle: {
                  color: '#1890ff'
                }
              },
              {
                name: '总房间数',
                type: 'bar',
                stack: 'total',
                emphasis: {
                  focus: 'series'
                },
                data: roomUsageData.totalRooms.map((total, index) => total - roomUsageData.occupiedRooms[index]),
                itemStyle: {
                  color: '#f0f0f0'
                }
              }
            ]
          }"
        />
      </el-card>
    </div>
    
    <!-- 最近活动 -->
    <el-card class="activity-card">
      <template #header>
        <span>最近活动</span>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(activity, index) in activities"
          :key="index"
          :timestamp="activity.time"
          :type="activity.type"
        >
          {{ activity.content }}
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import {
  User,
  OfficeBuilding,
  School,
  Tools,
  Histogram
} from '@element-plus/icons-vue'
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'

// 注册必要的组件
use([CanvasRenderer, PieChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

// 统计数据
const statistics = ref({
  totalStudents: 0,
  totalRooms: 0,
  totalBuildings: 0,
  pendingRepairs: 0
})

// 最近活动
const activities = ref([])

// 图表数据
const studentDistributionData = ref({
  pieData: [
    { value: 0, name: '男生' },
    { value: 0, name: '女生' }
  ]
})

const roomUsageData = ref({
  buildingNames: [],
  occupiedRooms: [],
  totalRooms: []
})

// 加载统计数据
const loadStatistics = async () => {
  try {
    const response = await axios.get('/api/dashboard/statistics')
    statistics.value = response.data || {
      totalStudents: 0,
      totalRooms: 0,
      totalBuildings: 0,
      pendingRepairs: 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败')
  }
}

// 加载最近活动
const loadActivities = async () => {
  try {
    const response = await axios.get('/api/dashboard/activities')
    activities.value = response.data || []
  } catch (error) {
    console.error('获取最近活动失败:', error)
    ElMessage.error('获取最近活动失败')
  }
}
// 加载学生分布数据
const loadStudentDistribution = async () => {
  try {
    // 从后端API获取数据
    const response = await axios.get('/api/dashboard/student-distribution')
    if (response.data && response.data.pieData) {
      studentDistributionData.value.pieData = response.data.pieData
    }
  } catch (error) {
    console.error('获取学生分布数据失败，使用默认数据:', error)
    // 使用默认数据作为备选
    studentDistributionData.value.pieData = [
      { value: 35, name: '男生' },
      { value: 25, name: '女生' }
    ]
  }
}

// 加载房间使用情况数据
const loadRoomUsage = async () => {
  try {
    // 从后端API获取数据
    const response = await axios.get('/api/dashboard/room-usage')
    if (response.data) {
      roomUsageData.value = {
        buildingNames: response.data.buildingNames || ['男1栋', '男2栋', '女1栋', '女2栋'],
        occupiedRooms: response.data.occupiedRooms || [45, 38, 42, 36],
        totalRooms: response.data.totalRooms || [60, 60, 60, 60]
      }
    }
  } catch (error) {
    console.error('获取房间使用情况数据失败，使用默认数据:', error)
    // 使用默认数据作为备选
    roomUsageData.value = {
      buildingNames: ['男1栋', '男2栋', '女1栋', '女2栋'],
      occupiedRooms: [45, 38, 42, 36],
      totalRooms: [60, 60, 60, 60]
    }
  }
}

// 初始化数据
onMounted(() => {
  Promise.all([
    loadStatistics(),
    loadActivities(),
    loadStudentDistribution(),
    loadRoomUsage()
  ])
})
</script>

<style scoped>
.dashboard h2 {
  margin-bottom: 20px;
  color: #333;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.student-icon { background: #1890ff; }
.room-icon { background: #52c41a; }
.building-icon { background: #faad14; }
.repair-icon { background: #f5222d; }

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 8px;
}

.chart {
  height: 300px;
}

.activity-card {
  border-radius: 8px;
}
</style>