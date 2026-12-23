<template>
  <div class="admin-experience">
    <div class="admin-header">
      <el-button type="primary" @click="$router.push('/admin/dashboard')">
        <el-icon><ArrowLeft /></el-icon>
        返回仪表盘
      </el-button>
      <h1>工作经历管理</h1>
      <el-button type="success" @click="openAdd">
        <el-icon><Plus /></el-icon>
        添加经历
      </el-button>
    </div>

    <div class="experience-content">
      <div class="table-wrapper">
        <el-table :data="experiences" style="width: 100%">
          <el-table-column prop="company" label="公司" min-width="160" />
          <el-table-column prop="position" label="职位" min-width="140" />
          <el-table-column prop="startDate" label="开始时间" width="120">
            <template #default="{ row }">{{ formatDate(row.startDate) }}</template>
          </el-table-column>
          <el-table-column prop="endDate" label="结束时间" width="120">
            <template #default="{ row }">{{ row.endDate ? formatDate(row.endDate) : '至今' }}</template>
          </el-table-column>
          <el-table-column prop="description" label="描述" min-width="200">
            <template #default="{ row }">
              <span class="desc-text">{{ row.description }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="technologies" label="技术栈" min-width="160">
            <template #default="{ row }">
              <div class="tech-tags">
                <el-tag v-for="tech in getTechArray(row.technologies)" :key="tech" type="info" size="small">
                  {{ tech }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deleteExperience(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 移动端卡片视图 -->
      <div class="mobile-card-list">
        <div v-for="exp in experiences" :key="exp.id" class="mobile-card">
          <div class="mobile-card-head">
            <h3>{{ exp.company }}</h3>
            <el-tag size="small" effect="dark">{{ exp.position }}</el-tag>
          </div>
          <div class="mobile-card-field">
            <span class="field-label">时间</span>
            <span class="field-value">
              {{ formatDate(exp.startDate) }} — {{ exp.endDate ? formatDate(exp.endDate) : '至今' }}
            </span>
          </div>
          <div class="mobile-card-field" v-if="exp.description">
            <span class="field-label">描述</span>
            <span class="field-value">{{ exp.description }}</span>
          </div>
          <div class="mobile-card-field" v-if="exp.technologies">
            <span class="field-label">技术栈</span>
            <div class="field-value tech-tags">
              <el-tag v-for="tech in getTechArray(exp.technologies)" :key="tech" type="info" size="small">
                {{ tech }}
              </el-tag>
            </div>
          </div>
          <div class="mobile-card-field">
            <span class="field-label">排序</span>
            <span class="field-value">{{ exp.sortOrder }}</span>
          </div>
          <div class="mobile-card-actions">
            <el-button type="primary" size="small" @click="openEdit(exp)">编辑</el-button>
            <el-button type="danger" size="small" plain @click="deleteExperience(exp.id)">删除</el-button>
          </div>
        </div>
        <div v-if="!experiences.length" class="mobile-empty">暂无数据</div>
      </div>

      <!-- 添加/编辑经历对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑工作经历' : '添加工作经历'"
        width="min(600px, 92vw)"
        append-to-body
        @closed="handleDialogClose"
      >
        <el-form
          ref="experienceFormRef"
          :model="experienceForm"
          :rules="experienceRules"
          label-width="100px"
        >
          <el-form-item label="公司名称" prop="company">
            <el-input v-model="experienceForm.company" placeholder="请输入公司名称" />
          </el-form-item>
          <el-form-item label="职位" prop="position">
            <el-input v-model="experienceForm.position" placeholder="请输入职位" />
          </el-form-item>
          <el-form-item label="开始时间" prop="startDate">
            <el-date-picker
              v-model="experienceForm.startDate"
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
                v-model="experienceForm.endDate"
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
          <el-form-item label="工作描述" prop="description">
            <el-input
              v-model="experienceForm.description"
              type="textarea"
              :rows="4"
              placeholder="请输入工作描述"
            />
          </el-form-item>
          <el-form-item label="技术栈" prop="technologies">
            <el-input
              v-model="experienceForm.technologies"
              placeholder="请输入技术栈，用逗号分隔"
            />
          </el-form-item>
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number
              v-model="experienceForm.sortOrder"
              :min="0"
              placeholder="请输入排序"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="saving" @click="submitExperience">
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

const experiences = ref([])
const dialogVisible = ref(false)
const experienceFormRef = ref()
const editingId = ref(null)
const isCurrent = ref(false)
const saving = ref(false)

const isEdit = computed(() => editingId.value !== null)

const experienceForm = reactive({
  company: '',
  position: '',
  startDate: '',
  endDate: '',
  description: '',
  technologies: '',
  sortOrder: 0
})

const experienceRules = {
  company: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  description: [{ required: true, message: '请输入工作描述', trigger: 'blur' }]
}

onMounted(() => {
  loadExperiences()
})

const loadExperiences = async () => {
  try {
    const response = await frontAPI.getExperiences()
    experiences.value = response.data || []
  } catch (error) {
    console.error('获取工作经历失败:', error)
    ElMessage.error('加载失败')
  }
}

const openAdd = () => {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

const openEdit = (exp) => {
  editingId.value = exp.id
  experienceForm.company = exp.company || ''
  experienceForm.position = exp.position || ''
  experienceForm.startDate = exp.startDate || ''
  experienceForm.endDate = exp.endDate || ''
  experienceForm.description = exp.description || ''
  experienceForm.technologies = exp.technologies || ''
  experienceForm.sortOrder = exp.sortOrder ?? 0
  isCurrent.value = !exp.endDate
  dialogVisible.value = true
}

const submitExperience = async () => {
  if (!experienceFormRef.value) return

  await experienceFormRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload = {
        company: experienceForm.company.trim(),
        position: experienceForm.position.trim(),
        startDate: experienceForm.startDate,
        endDate: isCurrent.value ? null : experienceForm.endDate,
        description: experienceForm.description,
        technologies: experienceForm.technologies,
        sortOrder: experienceForm.sortOrder
      }
      if (isEdit.value) {
        await adminAPI.updateExperience(editingId.value, payload)
        ElMessage.success('工作经历更新成功')
      } else {
        await adminAPI.createExperience(payload)
        ElMessage.success('工作经历添加成功')
      }
      dialogVisible.value = false
      loadExperiences()
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
      console.error(error)
    } finally {
      saving.value = false
    }
  })
}

const deleteExperience = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条工作经历吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminAPI.deleteExperience(id)
    ElMessage.success('删除成功')
    loadExperiences()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除失败:', error)
    }
  }
}

const getTechArray = (techString) => {
  if (!techString) return []
  return techString.split(',').map(tech => tech.trim()).filter(Boolean)
}

const resetForm = () => {
  experienceForm.company = ''
  experienceForm.position = ''
  experienceForm.startDate = ''
  experienceForm.endDate = ''
  experienceForm.description = ''
  experienceForm.technologies = ''
  experienceForm.sortOrder = 0
  isCurrent.value = false
}

const handleDialogClose = () => {
  editingId.value = null
  resetForm()
  experienceFormRef.value?.clearValidate()
}

watch(isCurrent, (val) => {
  if (val) {
    experienceForm.endDate = null
  }
})
</script>

<style scoped>
.admin-experience {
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

.experience-content {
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

.experience-content :deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 245, 255, 0.1);
  --el-table-row-hover-bg-color: rgba(0, 245, 255, 0.06);
  --el-table-border-color: rgba(255, 255, 255, 0.08);
  --el-table-text-color: #d4d4d4;
  --el-table-header-text-color: #00f5ff;
  background: transparent;
}

.experience-content :deep(.el-table th.el-table__cell) {
  background: rgba(0, 245, 255, 0.1);
  color: #00f5ff;
  border-bottom: 2px solid rgba(0, 245, 255, 0.2);
}

.experience-content :deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.experience-content :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.desc-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.tech-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.date-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

@media (max-width: 639px) {
  .admin-header {
    gap: 12px;
  }
  .experience-content {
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
