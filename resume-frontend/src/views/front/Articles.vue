<template>
  <div class="articles">
    <div class="articles-header">
      <el-button
        type="primary"
        @click="$router.push('/')"
        class="return-btn"
      >
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <h1>文章</h1>
      <div class="header-line"></div>
    </div>

    <div class="articles-content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="articles.length === 0" class="state-text">暂无文章</div>

      <div v-else class="article-list">
        <article
          v-for="article in articles"
          :key="article.id"
          class="article-row"
          @click="$router.push('/articles/' + article.id)"
        >
          <div class="article-cover">
            <el-image
              :src="article.coverImage || ''"
              fit="cover"
              class="cover-image"
            >
              <template #error>
                <div class="cover-placeholder">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>

          <div class="article-main">
            <div class="title-line">
              <span v-if="article.isTop" class="top-badge">置顶</span>
              <h3>{{ article.title }}</h3>
            </div>

            <p class="article-summary">{{ article.summary || stripHtml(article.content).substring(0, 120) }}</p>

            <div class="article-meta">
              <span class="meta-item update-time">博文更新于 {{ formatDate(article.updatedTime || article.createdTime) }}</span>
              <span class="meta-item"><el-icon><View /></el-icon>{{ article.viewCount || 0 }} 阅读</span>
              <span v-for="tag in getTagArray(article.tags)" :key="tag" class="meta-tag">#{{ tag }}</span>
            </div>
          </div>
        </article>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { frontAPI } from '@/api'
import { Picture, ArrowLeft, View } from '@element-plus/icons-vue'
import { formatDate } from '@/utils'

const articles = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const response = await frontAPI.getArticles()
    // 只显示已发布的文章，置顶优先，按排序和日期排列
    articles.value = (response.data || [])
      .filter(a => a.status === 'published')
      .sort((a, b) => {
        if (a.isTop !== b.isTop) return b.isTop - a.isTop
        if (a.sortOrder !== b.sortOrder) return a.sortOrder - b.sortOrder
        return new Date(b.updatedTime || b.createdTime) - new Date(a.updatedTime || a.createdTime)
      })
  } catch (error) {
    console.error('获取文章数据失败:', error)
  } finally {
    loading.value = false
  }
})

const getTagArray = (tagString) => {
  if (!tagString) return []
  return tagString.split(',').map(tag => tag.trim()).filter(Boolean)
}

const stripHtml = (html) => (html || '').replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim()
</script>

<style scoped>
.articles {
  padding: clamp(40px, 8vw, 60px) 16px;
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0a0a 0%, #1a1a2e 100%);
}

.articles-header {
  text-align: center;
  margin-bottom: clamp(30px, 6vw, 50px);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  position: relative;
}

.articles-header h1 {
  font-size: clamp(1.8rem, 5vw, 2.5rem);
  color: #ffffff;
  margin-bottom: 20px;
  background: linear-gradient(45deg, #00f5ff, #ff00ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-line {
  width: 100px;
  height: 3px;
  background: linear-gradient(45deg, #00f5ff, #ff00ff);
  margin: 0 auto;
}

.return-btn {
  position: absolute;
  left: 20px;
  top: 20px;
  background: linear-gradient(45deg, #00f5ff, #ff00ff);
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 25px;
  font-weight: bold;
  box-shadow: 0 4px 15px rgba(0, 245, 255, 0.3);
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.return-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 245, 255, 0.5);
  background: linear-gradient(45deg, #00d9ff, #e500ff);
}

.articles-content {
  max-width: 1000px;
  margin: 0 auto;
}

.state-text {
  text-align: center;
  color: #888;
  padding: 60px 0;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.article-row {
  display: flex;
  gap: 20px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s ease;
}

.article-row:hover {
  border-color: rgba(0, 245, 255, 0.45);
  box-shadow: 0 8px 24px rgba(0, 245, 255, 0.12);
  transform: translateY(-2px);
}

.article-cover {
  width: 220px;
  aspect-ratio: 16 / 9;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
}

.cover-image {
  width: 100%;
  height: 100%;
  display: block;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  color: rgba(0, 245, 255, 0.4);
  font-size: 2rem;
}

.article-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.title-line {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.title-line h3 {
  color: #ffffff;
  font-size: clamp(1.05rem, 2.5vw, 1.25rem);
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}

.article-row:hover .title-line h3 {
  color: #00f5ff;
}

.top-badge {
  background: linear-gradient(45deg, #ffaa00, #ff6600);
  color: #fff;
  font-size: 0.72rem;
  padding: 2px 8px;
  border-radius: 4px;
  flex-shrink: 0;
}

.article-summary {
  color: #aaaaaa;
  font-size: 0.92rem;
  line-height: 1.65;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  margin-top: auto;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  color: #888888;
  font-size: 0.82rem;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.meta-tag {
  color: #00f5ff;
  opacity: 0.85;
}

@media (max-width: 639px) {
  .article-row {
    flex-direction: column;
    gap: 12px;
    padding: 16px;
  }
  .article-cover {
    width: 100%;
  }
  .return-btn {
    position: relative;
    left: auto;
    top: auto;
    align-self: flex-start;
    margin-bottom: 8px;
  }
}
</style>
