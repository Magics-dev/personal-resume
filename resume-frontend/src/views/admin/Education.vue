<template>
  <div class="admin-education">
    <div class="admin-header">
      <el-button type="primary" @click="$router.push('/admin/dashboard')">
        <el-icon><ArrowLeft /></el-icon>
        返回仪表盘
      </el-button>
      <h1>教育背景管理</h1>
      <el-button type="success" @click="openAdd">
        <el-icon><Plus /></el-icon>
        添加教育
      </el-button>
    </div>

    <div class="education-content">
      <div class="table-wrapper">
        <el-table :data="educations" style="width: 100%">
          <el-table-column prop="school" label="学校" min-width="160" />
          <el-table-column prop="major" label="专业" min-width="150" />
          <el-table-column prop="degree" label="学历" width="100" />
          <el-table-column prop="startDate" label="开始时间" width="130">
            <template #default="{ row }">{{ formatDate(row.startDate) }}</template>
          </el-table-column>
          <el-table-column prop="endDate" label="结束时间" width="130">
            <template #default="{ row }">{{ row.endDate ? formatDate(row.endDate) : '至今' }}</template>
          </el-table-column>
          <el-table-column prop="description" label="描述" min-width="200">
            <template #default="{ row }">
              <span class="desc-text">{{ row.description }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="90" align="center" />
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deleteEducation(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 移动端卡片视图 -->
      <div class="mobile-card-list">
        <div v-for="edu in educations" :key="edu.id" class="mobile-card">
          <div class="mobile-card-head">
            <h3>{{ edu.school }}</h3>
            <el-tag size="small" effect="dark">{{ edu.degree }}</el-tag>
          </div>
          <div class="mobile-card-field">
            <span class="field-label">专业</span>
            <span class="field-value">{{ edu.major }}</span>
          </div>
          <div class="mobile-card-field">
            <span class="field-label">时间</span>
            <span class="field-value">
              {{ formatDate(edu.startDate) }} — {{ edu.endDate ? formatDate(edu.endDate) : '至今' }}
            </span>
          </div>
          <div class="mobile-card-field" v-if="edu.description">
            <span class="field-label">描述</span>
            <span class="field-value">{{ edu.description }}</span>
          </div>
          <div class="mobile-card-field">
            <span class="field-label">排序</span>
            <span class="field-value">{{ edu.sortOrder }}</span>
          </div>
          <div class="mobile-card-actions">
            <el-button type="primary" size="small" @click="openEdit(edu)">编辑</el-button>
            <el-button type="danger" size="small" plain @click="deleteEducation(edu.id)">删除</el-button>
          </div>
        </div>
        <div v-if="!educations.length" class="mobile-empty">暂无数据</div>
      </div>

      <!-- 添加/编辑教育对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑教育背景' : '添加教育背景'"
        class="education-dialog"
        width="min(560px, 92vw)"
        append-to-body
        @closed="handleDialogClose"
      >
        <el-form
          ref="educationFormRef"
          :model="educationForm"
          :rules="educationRules"
          label-width="100px"
        >
          <el-form-item label="学校名称" prop="school">
            <el-input v-model="educationForm.school" placeholder="请输入学校名称" />
          </el-form-item>
          <el-form-item label="专业" prop="major">
            <el-input v-model="educationForm.major" placeholder="请输入专业" />
          </el-form-item>
          <el-form-item label="学历" prop="degree">
            <el-select v-model="educationForm.degree" placeholder="请选择学历" style="width: 100%">
              <el-option label="专科" value="专科" />
              <el-option label="本科" value="本科" />
              <el-option label="硕士" value="硕士" />
              <el-option label="博士" value="博士" />
            </el-select>
          </el-form-item>
          <el-form-item label="开始时间" prop="startDate">
            <el-date-picker
              v-model="educationForm.startDate"
              type="date"
              placeholder="选择开始时间"
              value-format="YYYY-MM-DD"
              format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="结束时间" prop="endDate">
            <div class="date-row">
              <el-date-picker
                v-model="educationForm.endDate"
                type="date"
                placeholder="选择结束时间（可选）"
                value-format="YYYY-MM-DD"
                format="YYYY-MM-DD"
                :disabled="isCurrent"
                style="flex: 1"
              />
              <el-checkbox v-model="isCurrent">至今</el-checkbox>
            </div>
          </el-form-item>
          <el-form-item label="描述" prop="description">
            <el-input
              v-model="educationForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入描述信息"
            />
          </el-form-item>
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number
              v-model="educationForm.sortOrder"
              :min="0"
              placeholder="请输入排序"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="saving" @click="submitEducation">
              {{ isEdit ? '保存' : '确定' }}
            </el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminAPI, frontAPI } from '@/api'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { formatDate } from '@/utils'

const educations = ref([])
const dialogVisible = ref(false)
const educationFormRef = ref()
const editingId = ref(null)
const isCurrent = ref(false)
const saving = ref(false)

const isEdit = computed(() => editingId.value !== null)

const educationForm = reactive({
  school: '',
  major: '',
  degree: '',
  startDate: '',
  endDate: '',
  description: '',
  sortOrder: 0
})

const educationRules = {
  school: [{ required: true, message: '请输入学校名称', trigger: 'blur' }],
  major: [{ required: true, message: '请输入专业', trigger: 'blur' }],
  degree: [{ required: true, message: '请选择学历', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }]
}

onMounted(() => {
  loadEducations()
})

const loadEducations = async () => {
  try {
    const response = await frontAPI.getEducation()
    educations.value = response.data || []
  } catch (error) {
    console.error('获取教育背景失败:', error)
    ElMessage.error('加载失败')
  }
}

const openAdd = () => {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

const openEdit = (edu) => {
  editingId.value = edu.id
  educationForm.school = edu.school || ''
  educationForm.major = edu.major || ''
  educationForm.degree = edu.degree || ''
  educationForm.startDate = edu.startDate || ''
  educationForm.endDate = edu.endDate || ''
  educationForm.description = edu.description || ''
  educationForm.sortOrder = edu.sortOrder ?? 0
  isCurrent.value = !edu.endDate
  dialogVisible.value = true
}

const submitEducation = async () => {
  if (!educationFormRef.value) return

  await educationFormRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload = {
        school: educationForm.school.trim(),
        major: educationForm.major.trim(),
        degree: educationForm.degree,
        startDate: educationForm.startDate,
        endDate: isCurrent.value ? null : educationForm.endDate,
        description: educationForm.description,
        sortOrder: educationForm.sortOrder
      }
      if (isEdit.value) {
        await adminAPI.updateEducation(editingId.value, payload)
        ElMessage.success('教育背景更新成功')
      } else {
        await adminAPI.createEducation(payload)
        ElMessage.success('教育背景添加成功')
      }
      dialogVisible.value = false
      loadEducations()
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
      console.error(error)
    } finally {
      saving.value = false
    }
  })
}

const deleteEducation = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条教育背景吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminAPI.deleteEducation(id)
    ElMessage.success('删除成功')
    loadEducations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除失败:', error)
    }
  }
}

const resetForm = () => {
  educationForm.school = ''
  educationForm.major = ''
  educationForm.degree = ''
  educationForm.startDate = ''
  educationForm.endDate = ''
  educationForm.description = ''
  educationForm.sortOrder = 0
  isCurrent.value = false
}

const handleDialogClose = () => {
  editingId.value = null
  resetForm()
  educationFormRef.value?.clearValidate()
}

watch(isCurrent, (val) => {
  if (val) {
    educationForm.endDate = null
  }
})
</script>

<style scoped>
.admin-education {
  padding: 20px;
  background: linear-gradient(135deg, #0a0a0a 0%, #1a1a2e 100%);
  min-height: 100vh;
}

.admin-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  flex-wrap: wrap;
  max-width: 1280px;
  margin-left: auto;
  margin-right: auto;
}

.admin-header h1 {
  color: #ffffff;
  font-size: clamp(1.3rem, 4vw, 1.8rem);
  background: linear-gradient(45deg, #00f5ff, #ff00ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  flex: 1;
}

.education-content {
  max-width: 1280px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: clamp(16px, 3vw, 30px);
}

.table-wrapper {
  width: 100%;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}

/* 移动端卡片视图（桌面端隐藏） */
.mobile-card-list {
  display: none;
  flex-direction: column;
  gap: 14px;
}

.mobile-card {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.mobile-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: wrap;
}

.mobile-card-head h3 {
  color: #ffffff;
  font-size: 1.05rem;
  margin: 0;
  word-break: break-word;
}

.mobile-card-field {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  font-size: 0.88rem;
  color: #cccccc;
  line-height: 1.6;
}

.field-label {
  color: #00f5ff;
  flex-shrink: 0;
  width: 56px;
}

.field-value {
  flex: 1;
  min-width: 0;
  word-break: break-word;
}

.mobile-card-actions {
  display: flex;
  gap: 10px;
  margin-top: 4px;
  padding-top: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.mobile-card-actions .el-button {
  flex: 1;
  margin-left: 0;
}

.mobile-empty {
  text-align: center;
  color: #888;
  padding: 30px 0;
}

.education-content :deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 245, 255, 0.1);
  --el-table-row-hover-bg-color: rgba(0, 245, 255, 0.06);
  --el-table-border-color: rgba(255, 255, 255, 0.08);
  --el-table-text-color: #d4d4d4;
  --el-table-header-text-color: #00f5ff;
  background: transparent;
}

.education-content :deep(.el-table th.el-table__cell) {
  background: rgba(0, 245, 255, 0.1);
  color: #00f5ff;
  border-bottom: 2px solid rgba(0, 245, 255, 0.2);
}

.education-content :deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.education-content :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.desc-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.date-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.education-dialog :deep(.el-dialog__body) {
  max-height: 65vh;
  overflow-y: auto;
}

@media (max-width: 639px) {
  .admin-header {
    gap: 12px;
  }
  .education-content {
    padding: 12px;
  }
  .table-wrapper {
    display: none;
  }
  .mobile-card-list {
    display: flex;
  }
}
</style>
