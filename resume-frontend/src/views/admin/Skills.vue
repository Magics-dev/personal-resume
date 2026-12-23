<template>
  <div class="admin-skills">
    <div class="admin-header">
      <el-button type="primary" @click="$router.push('/admin/dashboard')">
        <el-icon><ArrowLeft /></el-icon>
        返回仪表盘
      </el-button>
      <h1>技能管理</h1>
      <el-button type="success" @click="openAdd">
        <el-icon><Plus /></el-icon>
        添加技能
      </el-button>
    </div>

    <div class="skills-content">
      <div class="table-wrapper">
        <el-table :data="skills" style="width: 100%">
          <el-table-column prop="name" label="技能名称" min-width="160" />
          <el-table-column prop="categoryName" label="分类" width="140">
            <template #default="{ row }">{{ row.categoryName || '其他' }}</template>
          </el-table-column>
          <el-table-column prop="level" label="熟练度" min-width="200">
            <template #default="{ row }">
              <el-progress :percentage="row.level" :color="getLevelColor(row.level)" />
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="100" align="center" />
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deleteSkill(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 移动端卡片视图 -->
      <div class="mobile-card-list">
        <div v-for="skill in skills" :key="skill.id" class="mobile-card">
          <div class="mobile-card-head">
            <h3>{{ skill.name }}</h3>
            <el-tag size="small" effect="dark" type="info">{{ skill.categoryName || '其他' }}</el-tag>
          </div>
          <div class="mobile-card-field">
            <span class="field-label">熟练度</span>
            <div class="field-value">
              <el-progress :percentage="skill.level" :color="getLevelColor(skill.level)" />
            </div>
          </div>
          <div class="mobile-card-field">
            <span class="field-label">排序</span>
            <span class="field-value">{{ skill.sortOrder }}</span>
          </div>
          <div class="mobile-card-actions">
            <el-button type="primary" size="small" @click="openEdit(skill)">编辑</el-button>
            <el-button type="danger" size="small" plain @click="deleteSkill(skill.id)">删除</el-button>
          </div>
        </div>
        <div v-if="!skills.length" class="mobile-empty">暂无数据</div>
      </div>

      <!-- 添加/编辑技能对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑技能' : '添加技能'"
        width="min(520px, 92vw)"
        append-to-body
        @closed="handleDialogClose"
      >
        <el-form
          ref="skillFormRef"
          :model="skillForm"
          :rules="skillRules"
          label-width="80px"
        >
          <el-form-item label="技能名称" prop="name">
            <el-input v-model="skillForm.name" placeholder="请输入技能名称" />
          </el-form-item>
          <el-form-item label="分类" prop="categoryName">
            <el-input v-model="skillForm.categoryName" placeholder="请输入分类名（如：前端技术）" />
          </el-form-item>
          <el-form-item label="熟练度" prop="level">
            <el-slider
              v-model="skillForm.level"
              :min="0"
              :max="100"
              show-input
            />
          </el-form-item>
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number
              v-model="skillForm.sortOrder"
              :min="0"
              placeholder="请输入排序"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="saving" @click="submitSkill">
              {{ isEdit ? '保存' : '确定' }}
            </el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminAPI, frontAPI } from '@/api'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'

const skills = ref([])
const dialogVisible = ref(false)
const skillFormRef = ref()
const editingId = ref(null)
const saving = ref(false)

const isEdit = computed(() => editingId.value !== null)

const skillForm = reactive({
  name: '',
  categoryName: '',
  level: 50,
  sortOrder: 0
})

const skillRules = {
  name: [{ required: true, message: '请输入技能名称', trigger: 'blur' }],
  level: [{ required: true, message: '请设置熟练度', trigger: 'blur' }],
  sortOrder: [{ required: true, message: '请设置排序', trigger: 'blur' }]
}

// 分类名 → ID 映射表
const categoryNameToId = new Map([
  ['前端技术', 1],
  ['后端技术', 2],
  ['数据库', 3],
  ['工具软件', 4]
])

const getCategoryName = (categoryId) => {
  for (const [name, id] of categoryNameToId) {
    if (id === categoryId) return name
  }
  return '其他'
}

const resolveCategoryId = (categoryName) => {
  if (!categoryName) return null
  const trimmed = categoryName.trim()
  if (categoryNameToId.has(trimmed)) return categoryNameToId.get(trimmed)
  const newId = categoryNameToId.size + 1
  categoryNameToId.set(trimmed, newId)
  return newId
}

onMounted(() => {
  loadSkills()
})

const loadSkills = async () => {
  try {
    const response = await frontAPI.getSkills()
    skills.value = (response.data || []).map(skill => ({
      ...skill,
      categoryName: getCategoryName(skill.categoryId)
    }))
  } catch (error) {
    console.error('获取技能列表失败:', error)
    ElMessage.error('加载失败')
  }
}

const openAdd = () => {
  editingId.value = null
  skillForm.name = ''
  skillForm.categoryName = ''
  skillForm.level = 50
  skillForm.sortOrder = 0
  dialogVisible.value = true
}

const openEdit = (skill) => {
  editingId.value = skill.id
  skillForm.name = skill.name || ''
  skillForm.categoryName = skill.categoryName || ''
  skillForm.level = skill.level ?? 50
  skillForm.sortOrder = skill.sortOrder ?? 0
  dialogVisible.value = true
}

const submitSkill = async () => {
  if (!skillFormRef.value) return

  await skillFormRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload = {
        name: skillForm.name.trim(),
        categoryId: resolveCategoryId(skillForm.categoryName),
        level: skillForm.level,
        sortOrder: skillForm.sortOrder
      }
      if (isEdit.value) {
        await adminAPI.updateSkill(editingId.value, payload)
        ElMessage.success('技能更新成功')
      } else {
        await adminAPI.createSkill(payload)
        ElMessage.success('技能添加成功')
      }
      dialogVisible.value = false
      loadSkills()
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
      console.error(error)
    } finally {
      saving.value = false
    }
  })
}

const deleteSkill = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个技能吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminAPI.deleteSkill(id)
    ElMessage.success('删除成功')
    loadSkills()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除失败:', error)
    }
  }
}

const handleDialogClose = () => {
  editingId.value = null
  skillFormRef.value?.clearValidate()
}

const getLevelColor = (level) => {
  if (level >= 80) return '#67c23a'
  if (level >= 60) return '#e6a23c'
  if (level >= 40) return '#f56c6c'
  return '#909399'
}
</script>

<style scoped>
.admin-skills {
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
  max-width: 1000px;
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

.skills-content {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: clamp(16px, 3vw, 30px);
  max-width: 1000px;
  margin: 0 auto;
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
}

.mobile-card-head h3 {
  color: #ffffff;
  font-size: 1.05rem;
  margin: 0;
  word-break: break-word;
}

.mobile-card-field {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 0.88rem;
  color: #cccccc;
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

.skills-content :deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 245, 255, 0.1);
  --el-table-row-hover-bg-color: rgba(0, 245, 255, 0.06);
  --el-table-border-color: rgba(255, 255, 255, 0.08);
  --el-table-text-color: #d4d4d4;
  --el-table-header-text-color: #00f5ff;
  background: transparent;
}

.skills-content :deep(.el-table th.el-table__cell) {
  background: rgba(0, 245, 255, 0.1);
  color: #00f5ff;
  border-bottom: 2px solid rgba(0, 245, 255, 0.2);
}

.skills-content :deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.skills-content :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.skills-content :deep(.el-progress-bar__outer) {
  background-color: rgba(255, 255, 255, 0.1);
}

@media (max-width: 639px) {
  .admin-header {
    gap: 12px;
  }
  .skills-content {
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
