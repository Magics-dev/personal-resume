<template>
  <div class="article-detail">
    <div class="detail-header">
      <el-button
        type="primary"
        @click="$router.push('/articles')"
        class="return-btn"
      >
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
    </div>

    <div class="detail-content" v-if="article">
      <h1 class="article-title">{{ article.title }}</h1>

      <div class="article-meta">
        <span class="meta-item">
          <el-icon><Clock /></el-icon>
          {{ formatDate(article.updatedTime || article.createdTime) }}
        </span>
        <span class="meta-item">
          <el-icon><View /></el-icon>
          {{ article.viewCount || 0 }} 阅读
        </span>
        <span v-if="article.isTop" class="top-badge">
          <el-icon><Top /></el-icon>
          置顶
        </span>
      </div>

      <div class="article-tags" v-if="article.tags">
        <el-tag
          v-for="tag in getTagArray(article.tags)"
          :key="tag"
          type="info"
          size="small"
        >
          {{ tag }}
        </el-tag>
      </div>

      <div class="article-body">
        <div
          v-if="isHtmlContent"
          class="article-html"
          v-html="safeContent"
        ></div>
        <div v-else class="article-text">{{ article.content }}</div>
      </div>
    </div>

    <div class="detail-content" v-else-if="!loading">
      <div class="loading-state">
        <el-icon class="loading-icon"><Picture /></el-icon>
        <p>文章不存在或已删除</p>
      </div>
    </div>

    <div class="detail-content" v-else>
      <div class="loading-state">
        <el-icon class="loading-icon"><Picture /></el-icon>
        <p>文章加载中...</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import DOMPurify from 'dompurify'
import { frontAPI } from '@/api'
import { Clock, ArrowLeft, Top, Picture, View } from '@element-plus/icons-vue'
import { formatDate } from '@/utils'

const route = useRoute()
const article = ref(null)
const loading = ref(true)

onMounted(async () => {
  const id = parseInt(route.params.id)
  try {
    const response = await frontAPI.getArticles()
    const articles = response.data || []
    article.value = articles.find(a => a.id === id) || null

    if (article.value) {
      // 阅读数 +1
      try {
        await frontAPI.viewArticle(id)
        article.value = {
          ...article.value,
          viewCount: (article.value.viewCount || 0) + 1
        }
      } catch (e) {
        console.error('更新阅读数失败:', e)
      }
    }
  } catch (error) {
    console.error('获取文章详情失败:', error)
  } finally {
    loading.value = false
  }
})

const getTagArray = (tagString) => {
  if (!tagString) return []
  return tagString.split(',').map(tag => tag.trim()).filter(Boolean)
}

const isHtmlContent = computed(() => {
  const content = article.value?.content || ''
  return /<[a-z][\s\S]*>/i.test(content)
})

// 渲染前用 DOMPurify 清洗 HTML，防止存储型 XSS
const safeContent = computed(() => {
  if (!isHtmlContent.value) return ''
  return DOMPurify.sanitize(article.value.content, {
    FORBID_TAGS: ['script', 'style', 'iframe', 'object', 'embed', 'form'],
    FORBID_ATTR: ['onerror', 'onload', 'onclick', 'onmouseover']
  })
})
</script>

<style scoped>
.article-detail {
  padding: clamp(40px, 8vw, 60px) 16px;
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0a0a 0%, #1a1a2e 100%);
}

.detail-header {
  max-width: 900px;
  margin: 0 auto clamp(20px, 4vw, 30px);
}

.return-btn {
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

.detail-content {
  max-width: 900px;
  margin: 0 auto;
}

.article-title {
  font-size: clamp(1.5rem, 5vw, 2.5rem);
  color: #ffffff;
  margin-bottom: 20px;
  background: linear-gradient(45deg, #00f5ff, #ff00ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1.3;
}

.article-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 20px;
  color: #888;
  font-size: 0.95rem;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.top-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(45deg, #ffaa00, #ff00ff);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.85rem;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 30px;
}

.article-tags .el-tag {
  background: rgba(0, 245, 255, 0.1);
  border-color: rgba(0, 245, 255, 0.3);
  color: #00f5ff;
}

.article-body {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: clamp(20px, 5vw, 40px);
  overflow-x: auto;
}

/* 纯文本 / 旧版 Markdown 内容 */
.article-text {
  color: #cccccc;
  line-height: 1.8;
  font-size: clamp(0.95rem, 2vw, 1.05rem);
  white-space: pre-wrap;
  word-break: break-word;
}

/* wangEditor 富文本输出样式 */
.article-html {
  color: #d4d4d4;
  line-height: 1.8;
  font-size: clamp(0.95rem, 2vw, 1.05rem);
  word-break: break-word;
}

.article-html :deep(p) {
  margin: 12px 0;
}

.article-html :deep(h1),
.article-html :deep(h2),
.article-html :deep(h3),
.article-html :deep(h4) {
  color: #ffffff;
  margin: 24px 0 12px;
  line-height: 1.4;
}

.article-html :deep(h1) { font-size: 1.8rem; }
.article-html :deep(h2) { font-size: 1.5rem; }
.article-html :deep(h3) { font-size: 1.25rem; }
.article-html :deep(h4) { font-size: 1.1rem; }

.article-html :deep(a) {
  color: #00f5ff;
  text-decoration: underline;
}

.article-html :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  display: block;
  margin: 12px auto;
}

.article-html :deep(blockquote) {
  margin: 16px 0;
  padding: 10px 16px;
  border-left: 4px solid #00f5ff;
  background: rgba(0, 245, 255, 0.08);
  color: #bbbbbb;
  border-radius: 0 8px 8px 0;
}

.article-html :deep(ul),
.article-html :deep(ol) {
  padding-left: 24px;
  margin: 12px 0;
}

.article-html :deep(li) {
  margin: 6px 0;
}

.article-html :deep(code) {
  background: rgba(0, 245, 255, 0.12);
  color: #00f5ff;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: Consolas, Monaco, 'Courier New', monospace;
  font-size: 0.9em;
}

.article-html :deep(pre) {
  background: #0d0d1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 16px;
  overflow-x: auto;
  margin: 16px 0;
}

.article-html :deep(pre code) {
  background: transparent;
  color: #d4d4d4;
  padding: 0;
}

.article-html :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
}

.article-html :deep(th),
.article-html :deep(td) {
  border: 1px solid rgba(255, 255, 255, 0.15);
  padding: 8px 12px;
  text-align: left;
}

.article-html :deep(th) {
  background: rgba(0, 245, 255, 0.1);
  color: #00f5ff;
}

.article-html :deep(hr) {
  border: none;
  border-top: 1px solid rgba(255, 255, 255, 0.15);
  margin: 24px 0;
}

.loading-state {
  text-align: center;
  padding: 100px 20px;
  color: #888;
}

.loading-icon {
  font-size: 3rem;
  margin-bottom: 15px;
  color: #00f5ff;
}

.loading-state p {
  font-size: 1.1rem;
}
</style>
