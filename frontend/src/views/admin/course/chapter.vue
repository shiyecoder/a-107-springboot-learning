<template>
  <div class="chapter-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课程章节管理 - {{ courseName }}</span>
          <el-button @click="$router.push('/admin/course')">返回课程列表</el-button>
        </div>
      </template>
      
      <div class="chapter-container">
        <!-- 左侧章节列表 -->
        <div class="chapter-list">
          <div class="list-header">
            <h4>章节列表</h4>
            <el-button type="primary" size="small" @click="showChapterDialog()">
              <el-icon><Plus /></el-icon>添加章节
            </el-button>
          </div>
          
          <div v-if="chapters.length === 0" class="empty-tip">
            暂无章节，请先添加章节
          </div>
          
          <div v-for="(chapter, index) in chapters" :key="chapter.id" 
               :class="['chapter-item', { active: currentChapter?.id === chapter.id }]"
               @click="selectChapter(chapter)">
            <div class="chapter-info">
              <span class="chapter-num">{{ index + 1 }}.</span>
              <span class="chapter-title">{{ chapter.title }}</span>
              <span class="video-count">{{ chapter.videos?.length || 0 }}个视频</span>
            </div>
            <div class="chapter-actions">
              <el-button type="primary" link size="small" @click.stop="showChapterDialog(chapter)">编辑</el-button>
              <el-button type="danger" link size="small" @click.stop="deleteChapter(chapter)">删除</el-button>
            </div>
          </div>
        </div>
        
        <!-- 右侧视频列表 -->
        <div class="video-list">
          <template v-if="currentChapter">
            <div class="list-header">
              <h4>{{ currentChapter.title }} - 视频列表</h4>
              <el-button type="primary" size="small" @click="showVideoDialog()">
                <el-icon><Plus /></el-icon>添加视频
              </el-button>
            </div>
            
            <div v-if="!currentChapter.videos?.length" class="empty-tip">
              暂无视频，请添加视频
            </div>
            
            <div v-for="(video, index) in currentChapter.videos" :key="video.id" class="video-item">
              <div class="video-info">
                <el-icon class="video-icon"><VideoPlay /></el-icon>
                <span class="video-num">{{ index + 1 }}.</span>
                <span class="video-title">{{ video.title }}</span>
                <el-tag v-if="video.isFree" size="small" type="success">试看</el-tag>
                <span class="video-duration">{{ formatDuration(video.duration) }}</span>
              </div>
              <div class="video-actions">
                <el-button type="primary" link size="small" @click="showVideoDialog(video)">编辑</el-button>
                <el-button type="danger" link size="small" @click="deleteVideo(video)">删除</el-button>
              </div>
            </div>

            <div class="material-section">
              <div class="list-header">
                <h4>{{ currentChapter.title }} - 资料列表</h4>
                <el-upload
                  :action="materialUploadUrl"
                  :headers="uploadHeaders"
                  :before-upload="beforeMaterialUpload"
                  :on-success="handleMaterialUploadSuccess"
                  :on-error="handleMaterialUploadError"
                  :show-file-list="false"
                >
                  <el-button type="primary" size="small" :loading="materialUploading">
                    <el-icon><Upload /></el-icon>上传资料
                  </el-button>
                </el-upload>
              </div>

              <div v-if="!currentMaterials.length" class="empty-tip">
                暂无资料，请上传资料
              </div>

              <div v-for="item in currentMaterials" :key="item.id" class="video-item">
                <div class="video-info">
                  <el-icon class="video-icon"><Folder /></el-icon>
                  <span class="video-title">{{ item.title || item.fileName }}</span>
                  <span class="video-duration">{{ formatFileSize(item.fileSize) }}</span>
                </div>
                <div class="video-actions">
                  <el-button type="primary" link size="small" @click="downloadMaterialFile(item)">下载</el-button>
                  <el-button type="danger" link size="small" @click="removeMaterial(item)">删除</el-button>
                </div>
              </div>
            </div>
          </template>
          <div v-else class="empty-tip">
            请先选择一个章节
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- 章节弹窗 -->
    <el-dialog v-model="chapterDialogVisible" :title="editingChapter ? '编辑章节' : '添加章节'" width="500px">
      <el-form :model="chapterForm" :rules="chapterRules" ref="chapterFormRef" label-width="80px">
        <el-form-item label="章节标题" prop="title">
          <el-input v-model="chapterForm.title" placeholder="请输入章节标题" />
        </el-form-item>
        <el-form-item label="章节描述">
          <el-input v-model="chapterForm.description" type="textarea" :rows="3" placeholder="请输入章节描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="chapterForm.sort" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="chapterDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveChapter" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 视频弹窗 -->
    <el-dialog v-model="videoDialogVisible" :title="editingVideo ? '编辑视频' : '添加视频'" width="600px">
      <el-form :model="videoForm" :rules="videoRules" ref="videoFormRef" label-width="80px">
        <el-form-item label="视频标题" prop="title">
          <el-input v-model="videoForm.title" placeholder="请输入视频标题" />
        </el-form-item>
        <el-form-item label="视频文件" prop="videoUrl">
          <div class="video-upload-area">
            <el-upload
              ref="uploadRef"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :before-upload="beforeVideoUpload"
              :on-success="handleVideoUploadSuccess"
              :on-error="handleVideoUploadError"
              :on-progress="handleVideoUploadProgress"
              :show-file-list="false"
              accept="video/*"
            >
              <el-button type="primary" :loading="uploading">
                <el-icon><Upload /></el-icon>
                {{ uploading ? `上传中 ${uploadProgress}%` : '选择视频文件' }}
              </el-button>
            </el-upload>
            <div v-if="videoForm.videoUrl" class="uploaded-info">
              <el-icon><VideoPlay /></el-icon>
              <span>视频已上传</span>
              <el-button type="danger" link size="small" @click="videoForm.videoUrl = ''">删除</el-button>
            </div>
            <div class="upload-tip">支持 MP4、AVI、MOV 格式，最大 500MB</div>
          </div>
        </el-form-item>
        <el-form-item label="视频时长">
          <el-input-number v-model="videoForm.duration" :min="0" placeholder="秒" />
          <span style="margin-left: 8px; color: #999;">秒</span>
        </el-form-item>
        <el-form-item label="是否试看">
          <el-switch v-model="videoForm.isFree" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="videoForm.sort" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="videoDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveVideo" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getCourseDetail } from '@/api/course'
import { getChapterList, addChapter, updateChapter, deleteChapter as deleteChapterApi } from '@/api/chapter'
import { addVideo, updateVideo, deleteVideo as deleteVideoApi } from '@/api/video'
import { addMaterial, deleteMaterial as deleteMaterialApi, getMaterialList, getMaterialDownloadUrl } from '@/api/material'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, VideoPlay, Upload, Folder } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'

const route = useRoute()
const courseId = route.params.id

const courseName = ref('')
const chapters = ref([])
const currentChapter = ref(null)
const saving = ref(false)
const materials = ref([])

// 章节表单
const chapterDialogVisible = ref(false)
const editingChapter = ref(null)
const chapterFormRef = ref()
const chapterForm = reactive({
  title: '',
  description: '',
  sort: 1
})
const chapterRules = {
  title: [{ required: true, message: '请输入章节标题', trigger: 'blur' }]
}

// 视频表单
const videoDialogVisible = ref(false)
const editingVideo = ref(null)
const videoFormRef = ref()
const videoForm = reactive({
  title: '',
  videoUrl: '',
  duration: 0,
  isFree: 0,
  sort: 1
})
const videoRules = {
  title: [{ required: true, message: '请输入视频标题', trigger: 'blur' }],
  videoUrl: [{ required: true, message: '请上传视频文件', trigger: 'change' }]
}

// 上传相关
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadUrl = '/api/file/upload'
const materialUploadUrl = '/api/file/upload'
const materialUploading = ref(false)
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken()}`
}))

const currentMaterials = computed(() => {
  if (!currentChapter.value?.id) return []
  return materials.value.filter(item => item.chapterId === currentChapter.value.id)
})

const formatDuration = (seconds) => {
  if (!seconds) return '00:00'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

const formatFileSize = (bytes) => {
  const num = Number(bytes || 0)
  if (!num) return '0 B'
  if (num < 1024) return `${num} B`
  if (num < 1024 * 1024) return `${(num / 1024).toFixed(1)} KB`
  if (num < 1024 * 1024 * 1024) return `${(num / 1024 / 1024).toFixed(1)} MB`
  return `${(num / 1024 / 1024 / 1024).toFixed(1)} GB`
}

const loadCourse = async () => {
  const res = await getCourseDetail(courseId)
  courseName.value = res.data.course?.title || ''
}

const loadChapters = async () => {
  const res = await getChapterList(courseId)
  chapters.value = res.data || []
  // 如果有选中的章节，更新其数据
  if (currentChapter.value) {
    currentChapter.value = chapters.value.find(c => c.id === currentChapter.value.id) || null
  }
}

const loadMaterials = async () => {
  const res = await getMaterialList(courseId)
  materials.value = res.data || []
}

const selectChapter = (chapter) => {
  currentChapter.value = chapter
}

// 章节操作
const showChapterDialog = (chapter = null) => {
  editingChapter.value = chapter
  if (chapter) {
    Object.assign(chapterForm, {
      title: chapter.title,
      description: chapter.description || '',
      sort: chapter.sort || 1
    })
  } else {
    Object.assign(chapterForm, {
      title: '',
      description: '',
      sort: chapters.value.length + 1
    })
  }
  chapterDialogVisible.value = true
}

const saveChapter = async () => {
  const valid = await chapterFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  saving.value = true
  try {
    const data = { ...chapterForm, courseId }
    if (editingChapter.value) {
      await updateChapter({ ...data, id: editingChapter.value.id })
      ElMessage.success('修改成功')
    } else {
      await addChapter(data)
      ElMessage.success('添加成功')
    }
    chapterDialogVisible.value = false
    loadChapters()
  } finally {
    saving.value = false
  }
}

const deleteChapter = async (chapter) => {
  try {
    await ElMessageBox.confirm(`确定要删除章节【${chapter.title}】吗？章节下的视频也会被删除`, '提示', { type: 'warning' })
    await deleteChapterApi(chapter.id)
    ElMessage.success('删除成功')
    if (currentChapter.value?.id === chapter.id) {
      currentChapter.value = null
    }
    loadChapters()
  } catch {}
}

// 视频操作
const showVideoDialog = (video = null) => {
  editingVideo.value = video
  if (video) {
    Object.assign(videoForm, {
      title: video.title,
      videoUrl: video.videoUrl || '',
      duration: video.duration || 0,
      isFree: video.isFree || 0,
      sort: video.sort || 1
    })
  } else {
    Object.assign(videoForm, {
      title: '',
      videoUrl: '',
      duration: 0,
      isFree: 0,
      sort: (currentChapter.value?.videos?.length || 0) + 1
    })
  }
  videoDialogVisible.value = true
}

const saveVideo = async () => {
  const valid = await videoFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  saving.value = true
  try {
    const data = { ...videoForm, chapterId: currentChapter.value.id }
    if (editingVideo.value) {
      await updateVideo({ ...data, id: editingVideo.value.id })
      ElMessage.success('修改成功')
    } else {
      await addVideo(data)
      ElMessage.success('添加成功')
    }
    videoDialogVisible.value = false
    loadChapters()
  } finally {
    saving.value = false
  }
}

const deleteVideo = async (video) => {
  try {
    await ElMessageBox.confirm(`确定要删除视频【${video.title}】吗？`, '提示', { type: 'warning' })
    await deleteVideoApi(video.id)
    ElMessage.success('删除成功')
    loadChapters()
  } catch {}
}

// 视频上传
const beforeVideoUpload = (file) => {
  const isVideo = file.type.startsWith('video/')
  const isLt500M = file.size / 1024 / 1024 < 500
  
  if (!isVideo) {
    ElMessage.error('只能上传视频文件!')
    return false
  }
  if (!isLt500M) {
    ElMessage.error('视频大小不能超过 500MB!')
    return false
  }
  
  uploading.value = true
  uploadProgress.value = 0
  return true
}

const handleVideoUploadProgress = (event) => {
  uploadProgress.value = Math.round(event.percent || 0)
}

const handleVideoUploadSuccess = (response) => {
  uploading.value = false
  if (response.code === 200) {
    videoForm.videoUrl = response.data.url
    ElMessage.success('视频上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

const handleVideoUploadError = () => {
  uploading.value = false
  ElMessage.error('上传失败，请重试')
}

const beforeMaterialUpload = (file) => {
  const isLt50M = file.size / 1024 / 1024 < 50
  if (!isLt50M) {
    ElMessage.error('资料大小不能超过 50MB!')
    return false
  }
  materialUploading.value = true
  return true
}

const handleMaterialUploadSuccess = async (response) => {
  materialUploading.value = false
  if (response.code !== 200) {
    ElMessage.error(response.msg || '上传失败')
    return
  }
  if (!currentChapter.value) {
    ElMessage.warning('请先选择章节')
    return
  }

  try {
    const fileName = response.data.fileName || '未命名文件'
    const extIndex = fileName.lastIndexOf('.')
    const fileType = extIndex > -1 ? fileName.substring(extIndex + 1) : ''
    await addMaterial({
      courseId,
      chapterId: currentChapter.value.id,
      title: fileName,
      fileUrl: response.data.url,
      fileName,
      fileType,
      fileSize: Number(response.data.fileSize || 0)
    })
    ElMessage.success('资料上传成功')
    loadMaterials()
  } catch (e) {
    ElMessage.error('资料保存失败')
  }
}

const handleMaterialUploadError = () => {
  materialUploading.value = false
  ElMessage.error('资料上传失败，请重试')
}

const downloadMaterialFile = (item) => {
  window.open(getMaterialDownloadUrl(item.id), '_blank')
}

const removeMaterial = async (item) => {
  try {
    await ElMessageBox.confirm(`确定要删除资料【${item.title || item.fileName}】吗？`, '提示', { type: 'warning' })
    await deleteMaterialApi(item.id)
    ElMessage.success('删除成功')
    loadMaterials()
  } catch {}
}

onMounted(() => {
  loadCourse()
  loadChapters()
  loadMaterials()
})
</script>

<style lang="scss" scoped>
.chapter-manage-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.chapter-container {
  display: flex;
  gap: 24px;
  min-height: 500px;
}

.chapter-list,
.video-list {
  flex: 1;
  background: #f8fafc;
  border-radius: 8px;
  padding: 16px;
  
  .list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    h4 {
      margin: 0;
      font-size: 15px;
      color: #1f2937;
    }
  }
  
  .empty-tip {
    text-align: center;
    color: #9ca3af;
    padding: 40px 0;
  }
}

.chapter-item {
  background: #fff;
  padding: 12px 16px;
  border-radius: 6px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 2px solid transparent;
  
  &:hover {
    border-color: #e2e8f0;
  }
  
  &.active {
    border-color: #2563eb;
    background: #eff6ff;
  }
  
  .chapter-info {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    
    .chapter-num {
      font-weight: 600;
      color: #2563eb;
    }
    
    .chapter-title {
      flex: 1;
      font-size: 14px;
      color: #1f2937;
    }
    
    .video-count {
      font-size: 12px;
      color: #9ca3af;
    }
  }
  
  .chapter-actions {
    display: flex;
    gap: 8px;
    justify-content: flex-end;
  }
}

.video-item {
  background: #fff;
  padding: 12px 16px;
  border-radius: 6px;
  margin-bottom: 8px;
  
  .video-info {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    
    .video-icon {
      color: #2563eb;
    }
    
    .video-num {
      font-weight: 500;
      color: #6b7280;
    }
    
    .video-title {
      flex: 1;
      font-size: 14px;
      color: #1f2937;
    }
    
    .video-duration {
      font-size: 12px;
      color: #9ca3af;
    }
  }
  
  .video-actions {
    display: flex;
    gap: 8px;
    justify-content: flex-end;
  }
}

.video-upload-area {
  .uploaded-info {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 12px;
    padding: 8px 12px;
    background: #f0fdf4;
    border-radius: 4px;
    color: #16a34a;
    font-size: 13px;
  }
  
  .upload-tip {
    margin-top: 8px;
    font-size: 12px;
    color: #9ca3af;
  }
}

.material-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}
</style>





