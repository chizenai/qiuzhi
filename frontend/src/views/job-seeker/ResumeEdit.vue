<template>
  <div class="resume-edit-page page-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/profile' }">个人中心</el-breadcrumb-item>
        <el-breadcrumb-item>简历编辑</el-breadcrumb-item>
      </el-breadcrumb>
      <div class="header-actions">
        <h2 class="page-title">简历编辑</h2>
        <el-button type="primary" @click="handleSave" :loading="loading">
          保存简历
        </el-button>
      </div>
    </div>
    
    <el-card class="resume-card">
      <template #header>
        <div class="card-header">
          <span><el-icon color="#667eea"><Document /></el-icon> 基本信息</span>
        </div>
      </template>
      
      <el-form
        ref="resumeFormRef"
        :model="resumeForm"
        :rules="resumeRules"
        label-width="120px"
        :inline="false"
      >
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="resumeForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="resumeForm.gender" placeholder="请选择性别" style="width: 100%;">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker
                v-model="resumeForm.birthDate"
                type="date"
                placeholder="选择出生日期"
                value-format="YYYY-MM-DD"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="resumeForm.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="电子邮箱" prop="email">
              <el-input v-model="resumeForm.email" placeholder="请输入电子邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="居住地址" prop="address">
              <el-input v-model="resumeForm.address" placeholder="请输入居住地址" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
    
    <el-card class="resume-card" style="margin-top: 24px;">
      <template #header>
        <div class="card-header">
          <span><el-icon color="#52c41a"><School /></el-icon> 教育背景</span>
        </div>
      </template>
      
      <el-form
        ref="resumeFormRef"
        :model="resumeForm"
        :rules="resumeRules"
        label-width="120px"
      >
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="学历" prop="education">
              <el-select v-model="resumeForm.education" placeholder="请选择学历" style="width: 100%;">
                <el-option label="高中及以下" value="高中及以下" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业" prop="major">
              <el-input v-model="resumeForm.major" placeholder="请输入专业" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="毕业院校" prop="school">
          <el-input v-model="resumeForm.school" placeholder="请输入毕业院校" />
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="resume-card" style="margin-top: 24px;">
      <template #header>
        <div class="card-header">
          <span><el-icon color="#fa8c16"><Briefcase /></el-icon> 求职意向</span>
        </div>
      </template>
      
      <el-form
        ref="resumeFormRef"
        :model="resumeForm"
        :rules="resumeRules"
        label-width="120px"
      >
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="工作年限" prop="workExperience">
              <el-select v-model="resumeForm.workExperience" placeholder="请选择工作年限" style="width: 100%;">
                <el-option label="应届毕业生" :value="0" />
                <el-option label="1年以内" :value="1" />
                <el-option label="1-3年" :value="2" />
                <el-option label="3-5年" :value="3" />
                <el-option label="5-10年" :value="5" />
                <el-option label="10年以上" :value="10" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望薪资" prop="expectedSalary">
              <el-select v-model="resumeForm.expectedSalary" placeholder="请选择期望薪资" style="width: 100%;">
                <el-option label="5K以下" value="5K以下" />
                <el-option label="5K-10K" value="5K-10K" />
                <el-option label="10K-15K" value="10K-15K" />
                <el-option label="15K-20K" value="15K-20K" />
                <el-option label="20K-30K" value="20K-30K" />
                <el-option label="30K以上" value="30K以上" />
                <el-option label="面议" value="面议" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="期望职位" prop="expectedPosition">
              <el-input v-model="resumeForm.expectedPosition" placeholder="请输入期望职位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望城市" prop="expectedCity">
              <el-input v-model="resumeForm.expectedCity" placeholder="请输入期望城市" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="自我介绍" prop="selfIntroduction">
          <el-input
            v-model="resumeForm.selfIntroduction"
            type="textarea"
            :rows="4"
            placeholder="请输入自我介绍"
          />
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '@/api'

const loading = ref(false)
const resumeFormRef = ref(null)

const resumeForm = reactive({
  realName: '',
  gender: null,
  birthDate: '',
  phone: '',
  email: '',
  address: '',
  education: '',
  major: '',
  school: '',
  workExperience: 0,
  expectedSalary: '',
  expectedPosition: '',
  expectedCity: '',
  selfIntroduction: ''
})

const resumeRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const handleSave = async () => {
  const valid = await resumeFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await api.put('/job-seekers/profile', resumeForm)
    ElMessage.success('简历保存成功')
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '保存失败')
  } finally {
    loading.value = false
  }
}

const fetchResume = async () => {
  try {
    const response = await api.get('/job-seekers/profile')
    const data = response.data
    if (data) {
      Object.assign(resumeForm, {
        realName: data.realName || '',
        gender: data.gender || null,
        birthDate: data.birthDate || '',
        phone: data.phone || '',
        email: data.email || '',
        address: data.address || '',
        education: data.education || '',
        major: data.major || '',
        school: data.school || '',
        workExperience: data.workExperience || 0,
        expectedSalary: data.expectedSalary || '',
        expectedPosition: data.expectedPosition || '',
        expectedCity: data.expectedCity || '',
        selfIntroduction: data.selfIntroduction || ''
      })
    }
  } catch (error) {
    console.error('获取简历失败:', error)
  }
}

onMounted(() => {
  fetchResume()
})
</script>

<style lang="scss" scoped>
.resume-edit-page {
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
  
  .page-header {
    margin-bottom: 24px;
    
    .header-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 16px;
      
      .page-title {
        font-size: 24px;
        font-weight: 600;
        color: #1a1a2e;
        margin: 0;
      }
    }
  }
  
  .resume-card {
    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
    }
  }
}
</style>
