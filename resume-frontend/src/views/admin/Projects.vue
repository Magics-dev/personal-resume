<template>
  <div class="admin-projects">
    <div class="admin-header">
      <el-button type="primary" @click="$router.push('/admin/dashboard')">
        <el-icon><ArrowLeft /></el-icon>
        返回仪表盘
      </el-button>
      <h1>项目管理</h1>
      <el-button type="success" @click="openAdd">
        <el-icon><Plus /></el-icon>
        添加项目
      </el-button>
    </div>

    <div class="projects-content">
      <div class="table-wrapper">
        <el-table :data="projects" style="width: 100%">
          <el-table-column prop="name" label="项目名称" min-width="150" />
          <el-table-column prop="description" label="描述" min-width="200">
            <template #default="{ row }">
              <span class="desc-text">{{ row.description }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="techStack" label="技术栈" min-width="160">
            <template #default="{ row }">
              <div class="tech-tags">
                <el-tag
                  v-for="tech in getTechArray(row.techStack)"
                  :key="tech"
                  type="info"
                  size="small"
                >
                  {{ tech }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="demoUrl" label="演示地址" width="160">
            <template #default="{ row }">
              <a v-if="row.demoUrl" :href="row.demoUrl" target="_blank" class="table-link">{{ row.demoUrl }}</a>
              <span v-else class="text-muted">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="githubUrl" label="GitHub" width="160">
            <template #default="{ row }">
              <a v-if="row.githubUrl" :href="row.githubUrl" target="_blank" class="table-link">{{ row.githubUrl }}</a>
              <span v-else class="text-muted">-</span>
            </template>
          </el-table-column>
          <el-table-column label="图片" width="110">
            <template #default="{ row }">
              <el-image
                v-if="row.imageUrl"
                :src="row.imageUrl"
                fit="cover"
                style="width: 60px; height: 40px; border-radius: 4px;"
                :preview-src-list="[row.imageUrl]"
              />
              <span v-else class="text-muted">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deleteProject(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 移动端卡片视图 -->
      <div class="mobile-card-list">
        <div v-for="project in projects" :key="project.id" class="mobile-card">
          <div class="mobile-card-cover" v-if="project.imageUrl">
            <el-image
              :src="project.imageUrl"
              fit="cover"
              class="mobile-cover-image"
              :preview-src-list="[project.imageUrl]"
            />
          </div>
          <div class="mobile-card-head">
            <h3>{{ project.name }}</h3>
          </div>
          <div class="mobile-card-field" v-if="project.description">
            <span class="field-label">描述</span>
            <span class="field-value">{{ project.description }}</span>
          </div>
          <div class="mobile-card-field" v-if="project.techStack">
            <span class="field-label">技术栈</span>
            <div class="field-value tech-tags">
              <el-tag
                v-for="tech in getTechArray(project.techStack)"
                :key="tech"
                type="info"
                size="small"
              >
                {{ tech }}
              </el-tag>
            </div>
          </div>
          <div class="mobile-card-field" v-if="project.demoUrl">
            <span class="field-label">演示</span>
            <a :href="project.demoUrl" target="_blank" class="field-value table-link">{{ project.demoUrl }}</a>
          </div>
          <div class="mobile-card-field" v-if="project.githubUrl">
            <span class="field-label">GitHub</span>
            <a :href="project.githubUrl" target="_blank" class="field-value table-link">{{ project.githubUrl }}</a>
          </div>
          <div class="mobile-card-field">
            <span class="field-label">排序</span>
            <span class="field-value">{{ project.sortOrder }}</span>
          </div>
          <div class="mobile-card-actions">
            <el-button type="primary" size="small" @click="openEdit(project)">编辑</el-button>
            <el-button type="danger" size="small" plain @click="deleteProject(project.id)">删除</el-button>
          </div>
        </div>
        <div v-if="!projects.length" class="mobile-empty">暂无数据</div>
      </div>

      <!-- 添加/编辑项目对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑项目' : '添加项目'"
        width="min(640px, 92vw)"
        append-to-body
        @closed="handleDialogClose"
      >
        <el-form
          ref="projectFormRef"
          :model="projectForm"
          :rules="projectRules"
          label-width="100px"
        >
          <el-form-item label="项目名称" prop="name">
            <el-input v-model="projectForm.name" placeholder="请输入项目名称" />
          </el-form-item>
          <el-form-item label="项目描述" prop="description">
            <el-input
              v-model="projectForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入项目描述"
            />
          </el-form-item>
          <el-form-item label="技术栈" prop="techStack">
            <el-input
              v-model="projectForm.techStack"
              placeholder="请输入技术栈，用逗号分隔"
            />
          </el-form-item>
          <el-form-item label="演示地址" prop="demoUrl">
            <el-input
              v-model="projectForm.demoUrl"
              placeholder="请输入在线演示地址"
            />
          </el-form-item>
          <el-form-item label="GitHub地址" prop="githubUrl">
            <el-input
              v-model="projectForm.githubUrl"
              placeholder="请输入GitHub地址"
            />
          </el-form-item>
          <el-form-item label="项目图片" prop="imageUrl">
            <div class="cover-upload">
              <el-upload
                class="cover-uploader"
                action="/api/admin/upload"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleImageSuccess"
                :before-upload="beforeImageUpload"
                :on-error="handleImageError"
              >
                <img v-if="projectForm.imageUrl" :src="projectForm.imageUrl" class="cover-preview" />
                <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
              </el-upload>
              <el-input
                v-model="projectForm.imageUrl"
                placeholder="或手动输入图片地址"
                class="cover-url-input"
              />
            </div>
          </el-form-item>
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number
              v-model="projectForm.sortOrder"
              :min="0"
              placeholder="请输入排序"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="saving" @click="submitProject">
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

const projects = ref([])
const dialogVisible = ref(false)
const projectFormRef = ref()
const editingId = ref(null)
const saving = ref(false)
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('adminToken') || ''}`
}

const isEdit = computed(() => editingId.value !== null)

const projectForm = reactive({
  name: '',
  description: '',
  techStack: '',
  demoUrl: '',
  githubUrl: '',
  imageUrl: '',
  sortOrder: 0
})

const projectRules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入项目描述', trigger: 'blur' }]
}

onMounted(() => {
  loadProjects()
})

const loadProjects = async () => {
  try {
    const response = await frontAPI.getProjects()
    projects.value = response.data || []
  } catch (error) {
    console.error('获取项目列表失败:', error)
    ElMessage.error('加载失败')
  }
}

const getTechArray = (techString) => {
  if (!techString) return []
  return techString.split(',').map(tech => tech.trim()).filter(Boolean)
}

const openAdd = () => {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

const openEdit = (project) => {
  editingId.value = project.id
  projectForm.name = project.name || ''
  projectForm.description = project.description || ''
  projectForm.techStack = project.techStack || ''
  projectForm.demoUrl = project.demoUrl || ''
  projectForm.githubUrl = project.githubUrl || ''
  projectForm.imageUrl = project.imageUrl || ''
  projectForm.sortOrder = project.sortOrder ?? 0
  dialogVisible.value = true
}

const submitProject = async () => {
  if (!projectFormRef.value) return

  await projectFormRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload = {
        name: projectForm.name.trim(),
        description: projectForm.description,
        techStack: projectForm.techStack,
        demoUrl: projectForm.demoUrl,
        githubUrl: projectForm.githubUrl,
        imageUrl: projectForm.imageUrl,
        sortOrder: projectForm.sortOrder
      }
      if (isEdit.value) {
        await adminAPI.updateProject(editingId.value, payload)
        ElMessage.success('项目更新成功')
      } else {
        await adminAPI.createProject(payload)
        ElMessage.success('项目添加成功')
      }
      dialogVisible.value = false
      loadProjects()
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
      console.error(error)
    } finally {
      saving.value = false
    }
  })
}

const deleteProject = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个项目吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminAPI.deleteProject(id)
    ElMessage.success('删除成功')
    loadProjects()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除失败:', error)
    }
  }
}

const resetForm = () => {
  projectForm.name = ''
  projectForm.description = ''
  projectForm.techStack = ''
  projectForm.demoUrl = ''
  projectForm.githubUrl = ''
  projectForm.imageUrl = ''
  projectForm.sortOrder = 0
}

const handleDialogClose = () => {
  editingId.value = null
  resetForm()
  projectFormRef.value?.clearValidate()
}

const handleImageSuccess = (response) => {
  if (response.url) {
    projectForm.imageUrl = response.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.error || '图片上传失败')
  }
}

const handleImageError = () => {
  ElMessage.error('图片上传失败')
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}
</script>

<style scoped>
.admin-projects {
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
  max-width: 1400px;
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

.projects-content {
  max-width: 1400px;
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

.mobile-card-cover {
  border-radius: 8px;
  overflow: hidden;
  aspect-ratio: 16 / 9;
}

.mobile-cover-image {
  width: 100%;
  height: 100%;
  display: block;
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
  word-break: break-all;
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

.projects-content :deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 245, 255, 0.1);
  --el-table-row-hover-bg-color: rgba(0, 245, 255, 0.06);
  --el-table-border-color: rgba(255, 255, 255, 0.08);
  --el-table-text-color: #d4d4d4;
  --el-table-header-text-color: #00f5ff;
  background: transparent;
}

.projects-content :deep(.el-table th.el-table__cell) {
  background: rgba(0, 245, 255, 0.1);
  color: #00f5ff;
  border-bottom: 2px solid rgba(0, 245, 255, 0.2);
}

.projects-content :deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.projects-content :deep(.el-table__inner-wrapper::before) {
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
  gap: 5px;
}

.table-link {
  color: #00f5ff;
  text-decoration: none;
  font-size: 0.85rem;
}

.table-link:hover {
  text-decoration: underline;
}

.text-muted {
  color: #888;
}

.cover-upload {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.cover-uploader {
  width: 200px;
  height: 120px;
  border: 2px dashed rgba(0, 245, 255, 0.3);
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: border-color 0.3s;
}

.cover-uploader:hover {
  border-color: #00f5ff;
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-uploader-icon {
  font-size: 28px;
  color: #00f5ff;
}

.cover-url-input {
  width: 100%;
}

@media (max-width: 639px) {
  .admin-header {
    gap: 12px;
  }
  .projects-content {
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
