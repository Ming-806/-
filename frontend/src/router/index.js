import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: (to) => {
      const authStore = useAuthStore();
      const storedUserType = localStorage.getItem('userType');
      // 学生用户直接跳转到我的宿舍页面，不使用仪表板
      return storedUserType === 'student' ? '/my-dormitory' : '/dashboard';
    },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '仪表板' }
      },
      {
        path: 'students',
        name: 'StudentManagement',
        component: () => import('../views/StudentManagement.vue'),
        meta: { title: '学生管理' }
      },
      {
        path: 'rooms',
        name: 'RoomManagement',
        component: () => import('../views/RoomManagement.vue'),
        meta: { title: '房间管理' }
      },
      {
        path: 'buildings',
        name: 'BuildingManagement',
        component: () => import('../views/BuildingManagement.vue'),
        meta: { title: '宿舍楼管理' }
      },
      {
        path: 'repairs',
        name: 'RepairManagement',
        component: () => import('../views/RepairManagement.vue'),
        meta: { title: '报修管理' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人信息' }
      },
      {
        path: 'my-dormitory',
        name: 'MyDormitory',
        component: () => import('../views/MyDormitory.vue'),
        meta: { title: '我的宿舍' }
      },
      {        path: 'apply-repair',        name: 'ApplyRepair',        component: () => import('../views/ApplyRepair.vue'),        meta: { title: '申请报修' }      },      {        path: 'repair-records',        name: 'RepairRecords',        component: () => import('../views/RepairRecords.vue'),        meta: { title: '保修记录' }      }
    ]
  }
]

const router = createRouter({
    history: createWebHistory('/dormitory/'),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  // 每次路由切换时都从localStorage恢复状态
  const storedToken = localStorage.getItem('token')
  const storedUser = localStorage.getItem('user')
  const storedUserType = localStorage.getItem('userType')
  
  if (storedToken) {
    authStore.token = storedToken
  }
  
  if (storedUser) {
    authStore.user = JSON.parse(storedUser)
  }
  
  if (storedUserType) {
    authStore.userType = storedUserType
  }
  
  if (to.path === '/login') {
    // 如果已经登录，跳转到首页
    if (authStore.isAuthenticated()) {
      next('/')
    } else {
      next()
    }
  } else {
    // 需要登录的页面
    if (!authStore.isAuthenticated()) {
      next('/login')
    } else {
      // 权限检查：学生只能访问特定页面
      const userType = authStore.getUserType()
      const studentRestrictedRoutes = ['StudentManagement', 'BuildingManagement', 'RoomManagement', 'RepairManagement', 'Dashboard']
      
      if (userType === 'student') {
        // 学生不能访问管理员页面和仪表板
        if (studentRestrictedRoutes.includes(to.name)) {
          // 学生尝试访问受限页面，跳转到我的宿舍页面
          next('/my-dormitory')
        } else {
          next()
        }
      } else {
        next()
      }
    }
  }
})

export default router