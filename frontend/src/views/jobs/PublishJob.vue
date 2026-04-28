<template>
  <div class="publish-job-page page-container">
    <h2 class="page-title">发布职位</h2>
    
    <el-card>
      <el-form 
        ref="jobFormRef" 
        :model="jobForm" 
        :rules="jobRules" 
        label-width="120px"
        class="job-form"
      >
        <el-row :gutter="24">
          <el-col :span="18">
            <el-form-item label="职位名称" prop="title">
              <el-input v-model="jobForm.title" placeholder="请输入职位名称" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="职位类型" prop="jobType">
              <el-select v-model="jobForm.jobType" placeholder="请选择" size="large" style="width: 100%">
                <el-option label="全职" value="全职" />
                <el-option label="兼职" value="兼职" />
                <el-option label="实习" value="实习" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="8">
            <el-form-item label="薪资范围" prop="salaryDisplay">
              <el-input v-model="jobForm.salaryDisplay" placeholder="例如：20K-30K" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="工作城市" prop="city">
              <el-select v-model="jobForm.city" placeholder="请选择城市" size="large" style="width: 100%">
                <el-option label="北京" value="北京" />
                <el-option label="上海" value="上海" />
                <el-option label="深圳" value="深圳" />
                <el-option label="广州" value="广州" />
                <el-option label="杭州" value="杭州" />
                <el-option label="成都" value="成都" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="职位类别" prop="category">
              <el-select v-model="jobForm.category" placeholder="请选择类别" size="large" style="width: 100%">
                <el-option label="技术开发" value="技术开发" />
                <el-option label="产品设计" value="产品设计" />
                <el-option label="市场营销" value="市场营销" />
                <el-option label="人力资源" value="人力资源" />
                <el-option label="财务金融" value="财务金融" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="8">
            <el-form-item label="学历要求" prop="education">
              <el-select v-model="jobForm.education" placeholder="请选择学历" size="large" style="width: 100%">
                <el-option label="不限" value="不限" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="工作经验" prop="workExperience">
              <el-select v-model="jobForm.workExperience" placeholder="请选择经验" size="large" style="width: 100%">
                <el-option label="不限" value="不限" />
                <el-option label="应届生" value="应届生" />
                <el-option label="1-3年" value="1-3年" />
                <el-option label="3-5年" value="3-5年" />
                <el-option label="5-10年" value="5-10年" />
                <el-option label="10年以上" value="10年以上" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="工作地址" prop="address">
              <el-input v-model="jobForm.address" placeholder="请输入详细地址" size="large" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="职位描述" prop="description">
          <el-input
            v-model="jobForm.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述职位职责、工作内容等..."
          />
        </el-form-item>
        
        <el-form-item label="任职要求" prop="requirements">
          <el-input
            v-model="jobForm.requirements"
            type="textarea"
            :rows="5"
            placeholder="请描述任职要求、技能要求等..."
          />
        </el-form-item>
        
        <el-form-item>
          <el-button size="large" @click="router.back()">取消</el-button>
          <el-button type="primary" size="large" :loading="submitting" @click="saveJob">
            保存草稿
          </el-button>
          <el-button type="success" size="large" :loading="submitting" @click="publishJob">
            立即发布
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()

const jobFormRef = ref(null)
const submitting = ref(false)

const jobForm = reactive({
  title: '',
  jobType: '全职',
  salaryDisplay: '',
  salaryMin: null,
  salaryMax: null,
  city: '',
  category: '',
  education: '',
  workExperience: '',
  address: '',
  description: '',
  requirements: ''
})

const jobRules = {
  title: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  salaryDisplay: [{ required: true, message: '请输入薪资范围', trigger: 'blur' }],
  city: [{ required: true, message: '请选择城市', trigger: 'change' }],
  category: [{ required: true, message: '请选择职位类别', trigger: 'change' }],
  description: [{ required: true, message: '请输入职位描述', trigger: 'blur' }]
}

const saveJob = async () => {
  const valid = await jobFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

const publishJob = async () => {
  const valid = await jobFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    await api.post('/jobs', jobForm)
    ElMessage.success('发布成功')
    router.push('/my-jobs')
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.publish-job-page {
  padding: 24px;
  max-width: 1000px;
  margin: 0 auto;
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 24px;
  }
  
  .job-form {
    padding: 20px;
  }
}
</style>
