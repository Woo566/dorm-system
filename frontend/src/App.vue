<!--
  根组件 App.vue
  只承担「路由出口」职责：真正渲染哪个页面完全由 router 决定，
  管理端布局 / 学生端布局 / 登录页都是它的子级视图。
-->
<template>
  <router-view />
</template>

<script setup>
// 根组件无需额外逻辑，所有页面逻辑放在各自的视图组件中
</script>

<style>
/* 让应用占满整个可视窗口，避免页面出现多余的滚动条 */
#app {
  width: 100%;
  height: 100%;
}
</style>
