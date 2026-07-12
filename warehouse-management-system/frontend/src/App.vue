<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  width: 100%;
  background: #F5F0E8;
}

@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@400;500;600;700&family=Quicksand:wght@300;400;500;600;700&display=swap');

* {
  font-family: 'Quicksand', 'Playfair Display', system-ui, -apple-system, sans-serif;
}

h1, h2, h3, .title, .main-title {
  font-family: 'Playfair Display', serif;
}

/* 让所有页面内容区高度由内容撑开，不固定 */
.dashboard {
  min-height: auto;
}

.dashboard .content {
  padding: 24px 32px;
  min-height: auto;
}

/* 所有页面容器高度由内容决定 */
.container,
.supplier-container,
.purchase-container,
.stock-container,
.issue-container,
.user-container,
.role-container,
.detail-container,
.home-container,
.material-container {
  min-height: auto !important;
  height: auto;
  padding: 20px;
  background: #F5F0E8;
  width: 100%;
}
</style>