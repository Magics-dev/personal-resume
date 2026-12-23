<template>
  <div class="admin-articles">
    <div class="admin-header">
      <el-button type="primary" @click="$router.push('/admin/dashboard')">
        <el-icon><ArrowLeft /></el-icon>
        返回仪表盘
      </el-button>
      <h1>文章管理</h1>
      <el-button type="success" @click="$router.push('/admin/articles/editor')">
        <el-icon><EditPen /></el-icon>
        写文章
      </el-button>
    </div>

    <div class="articles-content">
      <div v-if="articles.length === 0" class="empty-state">
        <el-icon><Document /></el-icon>
        <p>还没有文章，点击「写文章」开始创作吧</p>
      </div>

      <div v-for="article in articles" :key="article.id" class="article-row">
        <div class="article-cover" @click="goEdit(article)">
          <img v-if="article.coverImage" :src="article.coverImage" alt="" />
          <div v-else class="cover-placeholder">
            <el-icon><Document /></el-icon>
          </div>
        </div>

        <div class="article-main">
          <div class="article-title-line">
            <span v-if="article.isTop" class="top-badge">置顶</span>
            <h3 class="article-title" @click="goEdit(article)">{{ article.title }}</h3>
            <el-tag :type="article.status === 'published' ? 'success' : 'info'" size="small">
              {{ article.status === 'published' ? '已发布' : '草稿' }}
            </el-tag>
          </div>

          <p class="article-summary">{{ article.summary || stripHtml(article.content).substring(0, 120) || '暂无摘要' }}</p>

          <div class="article-meta">
            <span>更新于 {{ formatDate(article.updatedTime || article.createdTime) }}</span>
            <span>·</span>
            <span>{{ article.viewCount || 0 }} 阅读</span>
            <span v-if="article.tags">·</span>
            <div v-if="article.tags" class="tag-list">
              <el-tag
                v-for="tag in getTagArray(article.tags)"
                :key="tag"
                type="info"
                size="small"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="article-actions">
          <el-button type="primary" size="small" @click="goEdit(article)">编辑</el-button>
          <el-button type="danger" size="small" plain @click="deleteArticle(article.id)">删除</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminAPI } from '@/api'
import { ArrowLeft, EditPen, Document } from '@element-plus/icons-vue'
import { formatDate } from '@/utils'

const router = useRouter()
const articles = ref([])

onMounted(() => {
  loadArticles()
})

const loadArticles = async () => {
  try {
    const response = await adminAPI.getArticles()
    articles.value = (response.data || []).sort(
      (a, b) => new Date(b.updatedTime || b.createdTime) - new Date(a.updatedTime || a.createdTime)
    )
  } catch (error) {
    console.error('获取文章列表失败:', error)
    ElMessage.error('加载失败')
  }
}

const getTagArray = (tagString) => {
  if (!tagString) return []
  return tagString.split(',').map(tag => tag.trim()).filter(Boolean)
}

const stripHtml = (html) => (html || '').replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim()

const goEdit = (article) => {
  router.push(`/admin/articles/editor/${article.id}`)
}

const deleteArticle = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇文章吗？删除后无法恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminAPI.deleteArticle(id)
    ElMessage.success('删除成功')
    loadArticles()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除失败:', error)
    }
  }
}
</script>

<style scoped>
.admin-articles {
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

.articles-content {
  max-width: 1200px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: clamp(12px, 2vw, 20px);
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #888;
}

.empty-state .el-icon {
  font-size: 3rem;
  color: #00f5ff;
  margin-bottom: 12px;
}

.article-row {
  display: flex;
  gap: 20px;
  padding: 20px 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  align-items: flex-start;
}

.article-row:last-child {
  border-bottom: none;
}

.article-cover {
  width: 200px;
  aspect-ratio: 16 / 9;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  background: rgba(0, 0, 0, 0.3);
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.article-cover:hover img {
  transform: scale(1.05);
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(0, 245, 255, 0.4);
  font-size: 2rem;
}

.article-main {
  flex: 1;
  min-width: 0;
}

.article-title-line {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.top-badge {
  background: linear-gradient(45deg, #ffaa00, #ff6600);
  color: #fff;
  font-size: 0.75rem;
  padding: 2px 8px;
  border-radius: 4px;
  flex-shrink: 0;
}

.article-title {
  color: #ffffff;
  font-size: 1.15rem;
  font-weight: 600;
  cursor: pointer;
  transition: color 0.2s;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 100%;
}

.article-title:hover {
  color: #00f5ff;
}

.article-summary {
  color: #999999;
  font-size: 0.9rem;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  color: #888888;
  font-size: 0.82rem;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.article-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}

.article-actions .el-button + .el-button {
  margin-left: 0;
}

@media (max-width: 639px) {
  .article-row {
    flex-wrap: wrap;
    gap: 12px;
  }
  .article-cover {
    width: 120px;
  }
  .article-main {
    flex-basis: calc(100% - 132px);
  }
  .article-actions {
    flex-direction: row;
    width: 100%;
  }
  .article-actions .el-button {
    flex: 1;
  }
}
</style>
