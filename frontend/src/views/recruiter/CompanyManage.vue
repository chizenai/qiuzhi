<template>
  <div class="company-manage-page page-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/profile' }">个人中心</el-breadcrumb-item>
        <el-breadcrumb-item>公司信息管理</el-breadcrumb-item>
      </el-breadcrumb>
      <div class="header-actions">
        <h2 class="page-title">公司信息管理</h2>
        <el-button type="primary" @click="handleSave" :loading="loading">
          保存信息
        </el-button>
      </div>
    </div>
    
    <el-card class="company-card">
      <template #header>
        <div class="card-header">
          <span><el-icon color="#52c41a"><OfficeBuilding /></el-icon> 基本信息</span>
        </div>
      </template>
      
      <el-form
        ref="companyFormRef"
        :model="companyForm"
        :rules="companyRules"
        label-width="120px"
      >
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="companyForm.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="companyForm.contactName" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="companyForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="companyForm.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        
        <el-form-item label="公司地址" prop="companyAddress">
          <el-input v-model="companyForm.companyAddress" placeholder="请输入公司地址" />
        </el-form-item>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="所属行业" prop="industry">
              <el-select v-model="companyForm.industry" placeholder="请选择所属行业" style="width: 100%;">
                <el-option label="互联网/电子商务" value="互联网/电子商务" />
                <el-option label="计算机软件" value="计算机软件" />
                <el-option label="IT服务/系统集成" value="IT服务/系统集成" />
                <el-option label="通信/电信/网络设备" value="通信/电信/网络设备" />
                <el-option label="电子/半导体/集成电路" value="电子/半导体/集成电路" />
                <el-option label="金融/投资/证券" value="金融/投资/证券" />
                <el-option label="教育/培训/院校" value="教育/培训/院校" />
                <el-option label="医疗/护理/卫生" value="医疗/护理/卫生" />
                <el-option label="广告/公关/市场推广" value="广告/公关/市场推广" />
                <el-option label="其他行业" value="其他行业" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公司规模" prop="scale">
              <el-select v-model="companyForm.scale" placeholder="请选择公司规模" style="width: 100%;">
                <el-option label="少于50人" value="少于50人" />
                <el-option label="50-100人" value="50-100人" />
                <el-option label="100-500人" value="100-500人" />
                <el-option label="500-1000人" value="500-1000人" />
                <el-option label="1000人以上" value="1000人以上" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="公司简介" prop="companyDescription">
          <el-input
            v-model="companyForm.companyDescription"
            type="textarea"
            :rows="4"
            placeholder="请输入公司简介"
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
const companyFormRef = ref(null)

const companyForm = reactive({
  companyName: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  companyAddress: '',
  industry: '',
  scale: '',
  companyDescription: ''
})

const companyRules = {
  companyName: [
    { required: true, message: '请输入公司名称', trigger: 'blur' }
  ],
  contactEmail: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  contactPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const handleSave = async () => {
  const valid = await companyFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await api.put('/recruiters/profile', companyForm)
    ElMessage.success('公司信息保存成功')
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '保存失败')
  } finally {
    loading.value = false
  }
}

const fetchCompanyInfo = async () => {
  try {
    const response = await api.get('/recruiters/profile')
    const data = response.data
    if (data) {
      Object.assign(companyForm, {
        companyName: data.companyName || '',
        contactName: data.contactName || '',
        contactPhone: data.contactPhone || '',
        contactEmail: data.contactEmail || '',
        companyAddress: data.companyAddress || '',
        industry: data.industry || '',
        scale: data.scale || '',
        companyDescription: data.companyDescription || ''
      })
    }
  } catch (error) {
    console.error('获取公司信息失败:', error)
  }
}

onMounted(() => {
  fetchCompanyInfo()
})
</script>

<style lang="scss" scoped>
.company-manage-page {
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
  
  .company-card {
    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
    }
  }
}
</style>
