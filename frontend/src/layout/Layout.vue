<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ 'sidebar-collapsed': isCollapsed }">
      <div class="sidebar-header">
        <h3 v-show="!isCollapsed">宿舍管理系统</h3>
        <el-icon v-show="isCollapsed"><House /></el-icon>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/dashboard" v-if="authStore.isAdmin()">
          <el-icon><DataBoard /></el-icon>
          <span>仪表板</span>
        </el-menu-item>
        
        <!-- 学生专属菜单 -->
        <el-menu-item index="/my-dormitory" v-if="!authStore.isAdmin()">
          <el-icon><House /></el-icon>
          <span>我的宿舍</span>
        </el-menu-item>
        
        <el-menu-item index="/apply-repair" v-if="!authStore.isAdmin()">
          <el-icon><Tools /></el-icon>
          <span>申请报修</span>
        </el-menu-item>
        
        <el-menu-item index="/repair-records" v-if="!authStore.isAdmin()">
          <el-icon><Tools /></el-icon>
          <span>保修记录</span>
        </el-menu-item>
        
        <!-- 管理员专属菜单 -->
        <template v-if="authStore.isAdmin()">
          <el-menu-item index="/students">
            <el-icon><User /></el-icon>
            <span>学生管理</span>
          </el-menu-item>
          
          <el-menu-item index="/rooms">
            <el-icon><OfficeBuilding /></el-icon>
            <span>房间管理</span>
          </el-menu-item>
          
          <el-menu-item index="/buildings">
            <el-icon><School /></el-icon>
            <span>宿舍楼管理</span>
          </el-menu-item>
        </template>
        
        <el-menu-item index="/repairs" v-if="authStore.isAdmin()">
          <el-icon><Tools /></el-icon>
          <span>报修管理</span>
        </el-menu-item>
        
        <el-menu-item index="/profile">
          <el-icon><UserFilled /></el-icon>
          <span>个人信息</span>
        </el-menu-item>
      </el-menu>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 顶部导航栏 -->
      <div class="header">
        <div class="header-left">
          <el-button
            @click="toggleSidebar"
            :icon="isCollapsed ? 'Expand' : 'Fold'"
            circle
            size="small"
          />
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRouteTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :icon="User" />
              <span class="username">{{ getUserDisplayName() }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      
      <!-- 页面内容 -->
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import {
  House,
  DataBoard,
  User,
  OfficeBuilding,
  School,
  Tools,
  Expand,
  Fold,
  UserFilled
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const isCollapsed = ref(false)

const activeMenu = computed(() => route.path)
const currentRouteTitle = computed(() => route.meta.title || '页面')
const userInfo = computed(() => authStore.user)

const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
}

const getUserDisplayName = () => {
  if (authStore.isAdmin()) {
    return userInfo.value?.username || '管理员'
  } else if (authStore.isStudent()) {
    return userInfo.value?.name ? `${userInfo.value.name} (学生)` : '学生'
  }
  return '用户'
}

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      
      authStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch {
      // 用户取消操作
    }
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.layout-container {
  display: flex;
  height: 100vh;
}

.sidebar {
  width: 240px;
  background: #001529;
  transition: width 0.3s;
  overflow: hidden;
}

.sidebar-collapsed {
  width: 64px;
}

.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  border-bottom: 1px solid #333;
}

.sidebar-header h3 {
  color: white;
  margin: 0;
}

.sidebar-menu {
  border: none;
  background: #001529;
}

.sidebar-menu :deep(.el-menu-item) {
  color: #bfbfbf;
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-menu-item.is-active) {
  background: #1890ff;
  color: white;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: 64px;
  background: white;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.breadcrumb {
  margin-left: 10px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.3s;
}

.user-info:hover {
  background: #f5f5f5;
}

.username {
  font-size: 14px;
  color: #333;
}

.content {
  flex: 1;
  padding: 20px;
  overflow: auto;
  background: #f5f5f5;
}
</style>