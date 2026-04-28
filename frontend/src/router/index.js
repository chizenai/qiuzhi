import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue')
      },
      {
        path: 'jobs',
        name: 'JobList',
        component: () => import('@/views/jobs/JobList.vue')
      },
      {
        path: 'jobs/:id',
        name: 'JobDetail',
        component: () => import('@/views/jobs/JobDetail.vue')
      },
      {
        path: 'login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue')
      },
      {
        path: 'register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue')
      },
      {
        path: 'forgot-password',
        name: 'ForgotPassword',
        component: () => import('@/views/auth/ForgotPassword.vue')
      },
      {
        path: 'help',
        name: 'HelpCenter',
        component: () => import('@/views/help/HelpCenter.vue')
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'apply-role',
        name: 'ApplyRole',
        component: () => import('@/views/user/ApplyRole.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'profile/settings',
        name: 'ProfileSettings',
        component: () => import('@/views/user/Settings.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'profile/change-password',
        name: 'ChangePassword',
        component: () => import('@/views/user/ChangePassword.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'profile/notifications',
        name: 'Notifications',
        component: () => import('@/views/user/Notifications.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'resume',
        name: 'ResumeEdit',
        component: () => import('@/views/job-seeker/ResumeEdit.vue'),
        meta: { requiresAuth: true, requiresJobSeeker: true }
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('@/views/job-seeker/Favorites.vue'),
        meta: { requiresAuth: true, requiresJobSeeker: true }
      },
      {
        path: 'interviews',
        name: 'Interviews',
        component: () => import('@/views/job-seeker/Interviews.vue'),
        meta: { requiresAuth: true, requiresJobSeeker: true }
      },
      {
        path: 'company',
        name: 'CompanyManage',
        component: () => import('@/views/recruiter/CompanyManage.vue'),
        meta: { requiresAuth: true, requiresRecruiter: true }
      },
      {
        path: 'admin/faq',
        name: 'FAQManage',
        component: () => import('@/views/admin/FAQManage.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'my-applications',
        name: 'MyApplications',
        component: () => import('@/views/jobs/MyApplications.vue'),
        meta: { requiresAuth: true, requiresJobSeeker: true }
      },
      {
        path: 'received-applications',
        name: 'ReceivedApplications',
        component: () => import('@/views/jobs/ReceivedApplications.vue'),
        meta: { requiresAuth: true, requiresRecruiter: true }
      },
      {
        path: 'publish-job',
        name: 'PublishJob',
        component: () => import('@/views/jobs/PublishJob.vue'),
        meta: { requiresAuth: true, requiresRecruiter: true }
      },
      {
        path: 'my-jobs',
        name: 'MyJobs',
        component: () => import('@/views/jobs/MyJobs.vue'),
        meta: { requiresAuth: true, requiresRecruiter: true }
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('@/views/messages/MessageList.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'messages/:userId',
        name: 'Chat',
        component: () => import('@/views/messages/Chat.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'exams',
        name: 'ExamList',
        component: () => import('@/views/exams/ExamList.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'exams/create',
        name: 'CreateExam',
        component: () => import('@/views/exams/CreateExam.vue'),
        meta: { requiresAuth: true, requiresRecruiter: true }
      },
      {
        path: 'exams/:id',
        name: 'ExamDetail',
        component: () => import('@/views/exams/ExamDetail.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'exams/take/:assignmentId',
        name: 'TakeExam',
        component: () => import('@/views/exams/TakeExam.vue'),
        meta: { requiresAuth: true, requiresJobSeeker: true }
      },
      {
        path: 'admin',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }
  
  if (to.meta.requiresAdmin && !userStore.isAdmin) {
    next({ name: 'Home' })
    return
  }
  
  if (to.meta.requiresJobSeeker && !userStore.isJobSeeker) {
    ElMessage.warning('请先申请成为求职者')
    next({ name: 'ApplyRole' })
    return
  }
  
  if (to.meta.requiresRecruiter && !userStore.isRecruiter) {
    ElMessage.warning('请先申请成为招聘者')
    next({ name: 'ApplyRole' })
    return
  }
  
  next()
})

export default router
