<template>
  <div>
    <h3>图片上传</h3>

    <el-upload
        :auto-upload="false"
        accept="image/*"
        @change="handleChange"
        :show-file-list="true"
    >
      <el-button type="primary">选择图片</el-button>
    </el-upload>

    <el-button
        type="success"
        @click="submitUpload"
        :loading="loading"
        style="margin-left:10px"
    >
      上传到服务器
    </el-button>

    <div v-if="imageUrl" style="margin-top:20px">
      <h4>上传成功，图片 URL：</h4>
      <p>{{ imageUrl }}</p>
      <img :src="imageUrl" style="max-width:400px" />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request.js'

const loading = ref(false)
const imageUrl = ref('')
let currentFile = null

// 选择图片
function handleChange(file) {
  currentFile = file.raw
}

// 上传图片
async function submitUpload() {
  if (!currentFile) {
    ElMessage.warning('请先选择图片')
    return
  }

  const formData = new FormData()
  formData.append('file', currentFile)

  loading.value = true

  try {
    const url = await request({
      url: '/upload/photo',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    imageUrl.value = url
    ElMessage.success('上传成功！')
  } catch (err) {
    ElMessage.error('上传失败')
    console.error(err)
  } finally {
    loading.value = false
  }
}
</script>