<template>
  <div class="article-editor-page">
    <div class="editor-header">
      <el-button type="primary" @click="$router.push('/admin/articles')">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
      <h1>{{ isEdit ? '编辑文章' : '写文章' }}</h1>
      <div class="header-actions">
        <el-button :loading="saving" @click="save('draft')">保存草稿</el-button>
        <el-button type="primary" :loading="saving" @click="save('published')">发布</el-button>
      </div>
    </div>

    <div class="editor-body">
      <el-input
        v-model="form.title"
        class="title-input"
        placeholder="请输入文章标题（5～100个字）"
        maxlength="100"
        show-word-limit
      />

      <div class="editor-wrapper">
        <Toolbar
          class="editor-toolbar"
          :editor="editorRef"
          :default-config="toolbarConfig"
          mode="default"
        />
        <Editor
          class="editor-content"
          v-model="form.content"
          :default-config="editorConfig"
          mode="default"
          @onCreated="handleCreated"
        />
      </div>

      <div class="settings-card">
        <div class="form-row">
          <div class="form-label">文章标签</div>
          <div class="form-control">
            <el-input v-model="form.tags" placeholder="多个标签用逗号分隔，例如：Vue3, 前端" />
            <div v-if="tagPreview.length" class="tag-preview">
              <el-tag v-for="tag in tagPreview" :key="tag" type="info" size="small">{{ tag }}</el-tag>
            </div>
          </div>
        </div>

        <div class="form-row">
          <div class="form-label">添加封面</div>
          <div class="form-control cover-control">
            <el-upload
              class="cover-uploader"
              action="/api/admin/upload"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleCoverSuccess"
              :before-upload="beforeCoverUpload"
              :on-error="() => ElMessage.error('封面上传失败')"
            >
              <div v-if="form.coverImage" class="cover-preview-wrap">
                <img :src="form.coverImage" class="cover-preview" />
                <span class="cover-change">更换封面</span>
              </div>
              <div v-else class="cover-placeholder">
                <el-icon><Plus /></el-icon>
                <span>从本地上传</span>
              </div>
            </el-upload>
            <el-input v-model="form.coverImage" placeholder="或手动输入图片地址" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-label">文章摘要</div>
          <div class="form-control">
            <el-input
              v-model="form.summary"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="摘要会在推荐、列表等场景外露，帮助读者快速了解内容"
            />
            <el-button class="auto-summary-btn" size="small" @click="fillSummaryFromContent">
              <el-icon><EditPen /></el-icon>
              一键将正文前 200 字符填入摘要
            </el-button>
          </div>
        </div>

        <div class="form-row">
          <div class="form-label">发布设置</div>
          <div class="form-control publish-settings">
            <div class="setting-item">
              <span class="setting-label">置顶</span>
              <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
            </div>
            <div class="setting-item">
              <span class="setting-label">排序</span>
              <el-input-number v-model="form.sortOrder" :min="0" size="small" />
            </div>
            <div class="setting-item" v-if="isEdit">
              <span class="setting-label">阅读数</span>
              <span class="view-count">{{ form.viewCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, shallowRef, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus, EditPen } from '@element-plus/icons-vue'
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { adminAPI } from '@/api'

const route = useRoute()
const router = useRouter()

const editorRef = shallowRef()
const saving = ref(false)
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('adminToken') || ''}`
}
const articleId = ref(route.params.id ? Number(route.params.id) : null)
const isEdit = computed(() => !!articleId.value)

const form = reactive({
  title: '',
  content: '',
  summary: '',
  coverImage: '',
  tags: '',
  status: 'draft',
  isTop: 0,
  sortOrder: 0,
  viewCount: 0
})

const tagPreview = computed(() =>
  (form.tags || '')
    .split(',')
    .map(t => t.trim())
    .filter(Boolean)
)

const toolbarConfig = {
  excludeKeys: ['group-video', 'fullScreen']
}

const editorConfig = {
  placeholder: '请输入文章正文...',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file, insertFn) {
        const formData = new FormData()
        formData.append('file', file)
        try {
          const res = await fetch('/api/admin/upload', {
            method: 'POST',
            headers: {
              Authorization: `Bearer ${localStorage.getItem('adminToken') || ''}`
            },
            body: formData
          }).then(r => r.json())
          if (res.url) {
            insertFn(res.url, '', '')
          } else {
            ElMessage.error(res.error || '图片上传失败')
          }
        } catch (e) {
          ElMessage.error('图片上传失败')
        }
      }
    }
  }
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) editor.destroy()
})

onMounted(async () => {
  if (!articleId.value) return
  try {
    const response = await adminAPI.getArticles()
    const found = (response.data || []).find(a => a.id === articleId.value)
    if (!found) {
      ElMessage.error('文章不存在')
      router.push('/admin/articles')
      return
    }
    form.title = found.title || ''
    form.content = found.content || ''
    form.summary = found.summary || ''
    form.coverImage = found.coverImage || ''
    form.tags = found.tags || ''
    form.status = found.status || 'draft'
    form.isTop = found.isTop || 0
    form.sortOrder = found.sortOrder || 0
    form.viewCount = found.viewCount || 0
  } catch (e) {
    ElMessage.error('加载文章失败')
  }
})

const stripHtml = (html) => (html || '').replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim()

const fillSummaryFromContent = () => {
  if (!stripHtml(form.content)) {
    ElMessage.warning('正文还是空的，先写点内容吧')
    return
  }
  form.summary = stripHtml(form.content).substring(0, 200)
}

const save = async (status) => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入文章标题')
    return
  }
  if (!stripHtml(form.content)) {
    ElMessage.warning('请输入文章内容')
    return
  }
  saving.value = true
  try {
    const payload = {
      title: form.title.trim(),
      content: form.content,
      summary: form.summary || stripHtml(form.content).substring(0, 200),
      coverImage: form.coverImage || '',
      tags: form.tags || '',
      status,
      isTop: form.isTop,
      sortOrder: form.sortOrder
    }
    if (isEdit.value) {
      await adminAPI.updateArticle(articleId.value, payload)
    } else {
      await adminAPI.createArticle(payload)
    }
    form.status = status
    ElMessage.success(status === 'published' ? '发布成功' : '草稿已保存')
    router.push('/admin/articles')
  } catch (e) {
    ElMessage.error('保存失败，请稍后重试')
    console.error(e)
  } finally {
    saving.value = false
  }
}

const handleCoverSuccess = (response) => {
  if (response.url) {
    form.coverImage = response.url
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(response.error || '封面上传失败')
  }
}

const beforeCoverUpload = (file) => {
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
.article-editor-page {
  padding: 20px;
  background: linear-gradient(135deg, #0a0a0a 0%, #1a1a2e 100%);
  min-height: 100vh;
}

.editor-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  max-width: 1100px;
  margin-left: auto;
  margin-right: auto;
}

.editor-header h1 {
  color: #ffffff;
  font-size: clamp(1.3rem, 4vw, 1.8rem);
  background: linear-gradient(45deg, #00f5ff, #ff00ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  flex: 1;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.editor-body {
  max-width: 1100px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.title-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 8px;
  padding: 8px 16px;
}

.title-input :deep(.el-input__inner) {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2329;
}

.editor-wrapper {
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.editor-toolbar {
  border-bottom: 1px solid #e5e7eb;
}

.editor-content {
  height: 500px !important;
  overflow-y: hidden;
}

.settings-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: clamp(16px, 3vw, 28px);
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.form-row {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.form-label {
  width: 88px;
  flex-shrink: 0;
  color: #bbbbbb;
  font-size: 0.92rem;
  padding-top: 6px;
}

.form-control {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.settings-card :deep(.el-input__wrapper),
.settings-card :deep(.el-textarea__inner) {
  background: rgba(255, 255, 255, 0.92);
}

.settings-card :deep(.el-textarea__inner) {
  color: #1f2329;
}

.tag-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.cover-control {
  flex-direction: row;
  flex-wrap: wrap;
  align-items: flex-start;
}

.cover-control > .el-input {
  flex: 1;
  min-width: 200px;
  max-width: 360px;
}

.cover-uploader {
  cursor: pointer;
}

.cover-placeholder,
.cover-preview-wrap {
  width: 200px;
  aspect-ratio: 16 / 9;
  border-radius: 8px;
  overflow: hidden;
}

.cover-placeholder {
  border: 2px dashed rgba(0, 245, 255, 0.35);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #00f5ff;
  font-size: 0.85rem;
  transition: border-color 0.2s;
}

.cover-placeholder:hover {
  border-color: #00f5ff;
}

.cover-preview-wrap {
  position: relative;
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cover-change {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  font-size: 0.85rem;
  opacity: 0;
  transition: opacity 0.2s;
}

.cover-preview-wrap:hover .cover-change {
  opacity: 1;
}

.auto-summary-btn {
  align-self: flex-start;
}

.publish-settings {
  flex-direction: row;
  flex-wrap: wrap;
  gap: 28px;
  align-items: center;
}

.setting-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.setting-label {
  color: #cccccc;
  font-size: 0.9rem;
}

.view-count {
  color: #00f5ff;
  font-weight: 600;
}

@media (max-width: 639px) {
  .editor-content {
    height: 380px !important;
  }
  .form-row {
    flex-direction: column;
    gap: 8px;
  }
  .form-label {
    width: auto;
    padding-top: 0;
  }
  .publish-settings {
    gap: 16px;
  }
}
</style>
