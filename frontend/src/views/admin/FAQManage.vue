<template>
  <div class="faq-manage-page page-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/admin' }">管理后台</el-breadcrumb-item>
        <el-breadcrumb-item>FAQ管理</el-breadcrumb-item>
      </el-breadcrumb>
      <div class="header-actions">
        <h2 class="page-title">FAQ管理</h2>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon> 添加问题
        </el-button>
      </div>
    </div>
    
    <el-card>
      <el-table :data="faqs" style="width: 100%;" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryTagType(row.category)">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="question" label="问题" min-width="250">
          <template #default="{ row }">
            <el-tooltip :content="row.question" placement="top">
              <span class="question-text">{{ row.question }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEditDialog(row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑问题' : '添加问题'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="faqFormRef"
        :model="faqForm"
        :rules="faqRules"
        label-width="100px"
      >
        <el-form-item label="分类" prop="category">
          <el-select v-model="faqForm.category" placeholder="请选择分类" style="width: 100%;">
            <el-option label="账户相关" value="账户相关" />
            <el-option label="求职者相关" value="求职者相关" />
            <el-option label="招聘者相关" value="招聘者相关" />
            <el-option label="其他问题" value="其他问题" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="问题" prop="question">
          <el-input
            v-model="faqForm.question"
            type="textarea"
            :rows="2"
            placeholder="请输入问题"
          />
        </el-form-item>
        
        <el-form-item label="答案" prop="answer">
          <el-input
            v-model="faqForm.answer"
            type="textarea"
            :rows="4"
            placeholder="请输入答案"
          />
        </el-form-item>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="faqForm.sortOrder" :min="0" :max="100" />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="faqForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const faqs = ref([])
const faqFormRef = ref(null)

const faqForm = reactive({
  id: null,
  category: '',
  question: '',
  answer: '',
  sortOrder: 0,
  status: 1
})

const faqRules = {
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  question: [
    { required: true, message: '请输入问题', trigger: 'blur' }
  ],
  answer: [
    { required: true, message: '请输入答案', trigger: 'blur' }
  ]
}

const getCategoryTagType = (category) => {
  const types = {
    '账户相关': 'primary',
    '求职者相关': 'success',
    '招聘者相关': 'warning',
    '其他问题': 'info'
  }
  return types[category] || 'info'
}

const fetchFAQs = async () => {
  loading.value = true
  try {
    const response = await api.get('/faq/admin/list')
    faqs.value = response.data
  } catch (error) {
    ElMessage.error('获取FAQ列表失败')
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  isEdit.value = false
  Object.assign(faqForm, {
    id: null,
    category: '',
    question: '',
    answer: '',
    sortOrder: 0,
    status: 1
  })
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  Object.assign(faqForm, {
    id: row.id,
    category: row.category,
    question: row.question,
    answer: row.answer,
    sortOrder: row.sortOrder,
    status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await faqFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await api.put(`/faq/admin/${faqForm.id}`, faqForm)
      ElMessage.success('更新成功')
    } else {
      await api.post('/faq/admin', faqForm)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchFAQs()
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该问题吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.delete(`/faq/admin/${row.id}`)
    ElMessage.success('删除成功')
    fetchFAQs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchFAQs()
})
</script>

<style lang="scss" scoped>
.faq-manage-page {
  padding: 24px;
  max-width: 1200px;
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
  
  .question-text {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}
</style>
