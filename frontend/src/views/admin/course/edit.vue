<template>
  <div class="course-edit-page">
    <el-card>
      <template #header>
        <span>{{ courseId ? '编辑课程' : '新增课程' }}</span>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 800px;">
        <el-form-item label="课程名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程分类" prop="categoryId">
          <el-tree-select v-model="form.categoryId" :data="categories" :props="{ label: 'name', value: 'id', children: 'children' }"
                          check-strictly placeholder="请选择分类" style="width: 100%;" />
        </el-form-item>
        
        <!-- 课程封面上传 -->
        <el-form-item label="课程封面">
          <div class="cover-upload">
            <el-upload
              class="cover-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <div v-if="form.cover" class="cover-preview">
                <img :src="getImageUrl(form.cover)" alt="课程封面" />
                <div class="cover-mask">
                  <el-icon><Plus /></el-icon>
                  <span>更换封面</span>
                </div>
              </div>
              <div v-else class="cover-placeholder">
                <el-icon size="32"><Plus /></el-icon>
                <span>上传封面</span>
              </div>
            </el-upload>
            <div class="cover-tips">
              <p>建议尺寸：800 x 450 像素</p>
              <p>支持 JPG、PNG 格式，最大 5MB</p>
            </div>
          </div>
        </el-form-item>
        
        <el-form-item label="难度等级" prop="level">
          <el-radio-group v-model="form.level">
            <el-radio :label="1">初级</el-radio>
            <el-radio :label="2">中级</el-radio>
            <el-radio :label="3">高级</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否免费">
          <el-radio-group v-model="form.isFree">
            <el-radio :label="1">免费</el-radio>
            <el-radio :label="0">收费</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="课程简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入课程简介" />
        </el-form-item>
        <el-form-item label="学习目标">
          <el-input v-model="form.objectives" type="textarea" :rows="4" placeholder="请输入学习目标" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">保存</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseDetail, addCourse, updateCourse, getCategoryTree } from '@/api/course'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'

const route = useRoute()
const router = useRouter()
const courseId = route.params.id
const submitting = ref(false)
const categories = ref([])
const formRef = ref()

const form = reactive({
  title: '', categoryId: null, cover: '', level: 1, isFree: 1, description: '', objectives: ''
})

const rules = {
  title: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  description: [{ required: true, message: '请输入课程简介', trigger: 'blur' }]
}

// 上传配置
const uploadUrl = '/api/file/upload/image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken()}`
}))

// 获取图片完整URL
const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return '/api' + url
}

// 上传前验证
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

// 上传成功
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.cover = response.data.url
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

// 上传失败
const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

const loadCourse = async () => {
  if (!courseId) return
  const res = await getCourseDetail(courseId)
  const course = res.data.course
  Object.assign(form, {
    title: course.title,
    categoryId: course.categoryId,
    cover: course.cover,
    level: course.level,
    isFree: course.isFree,
    description: course.description,
    objectives: course.objectives
  })
}

const loadCategories = async () => {
  const res = await getCategoryTree()
  categories.value = res.data || []
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (courseId) {
      await updateCourse({ ...form, id: courseId })
      ElMessage.success('修改成功')
    } else {
      await addCourse(form)
      ElMessage.success('新增成功')
    }
    router.push('/admin/course')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadCourse()
})
</script>

<style lang="scss" scoped>
.course-edit-page {
  .el-card { border-radius: 8px; }
  
  .cover-upload {
    display: flex;
    align-items: flex-start;
    gap: 20px;
  }
  
  .cover-uploader {
    :deep(.el-upload) {
      width: 240px;
      height: 135px;
      border: 2px dashed #e2e8f0;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;
      overflow: hidden;
      
      &:hover {
        border-color: #2563eb;
      }
    }
  }
  
  .cover-preview {
    width: 100%;
    height: 100%;
    position: relative;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .cover-mask {
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, 0.5);
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #fff;
      opacity: 0;
      transition: opacity 0.3s;
      
      .el-icon {
        font-size: 24px;
        margin-bottom: 4px;
      }
      
      span {
        font-size: 13px;
      }
    }
    
    &:hover .cover-mask {
      opacity: 1;
    }
  }
  
  .cover-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #94a3b8;
    background: #f8fafc;
    
    .el-icon {
      margin-bottom: 8px;
    }
    
    span {
      font-size: 13px;
    }
  }
  
  .cover-tips {
    p {
      margin: 0 0 4px;
      font-size: 12px;
      color: #94a3b8;
    }
  }
}
</style>
