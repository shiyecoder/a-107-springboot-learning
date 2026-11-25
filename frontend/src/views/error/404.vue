<template>
  <div class="error-page">
    <div class="error-content">
      <h1>404</h1>
      <p>抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.error-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-color);
  
  .error-content {
    text-align: center;
    
    h1 {
      font-size: 120px;
      font-weight: 700;
      color: var(--primary-color);
      margin: 0;
      line-height: 1;
    }
    
    p {
      font-size: 18px;
      color: #6b7280;
      margin: 24px 0 32px;
    }
  }
}
</style>








