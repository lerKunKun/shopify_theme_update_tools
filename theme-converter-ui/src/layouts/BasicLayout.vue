<template>
  <a-layout style="min-height: 100vh">
    <a-layout-sider v-model:collapsed="collapsed" collapsible theme="dark" :width="220">
      <div class="logo">
        <h2 v-if="!collapsed">Theme Converter</h2>
        <h2 v-else>TC</h2>
      </div>
      <a-menu v-model:selectedKeys="selectedKeys" theme="dark" mode="inline" @click="onMenuClick">
        <a-menu-item key="/convert">
          <swap-outlined />
          <span>模板转换</span>
        </a-menu-item>
        <a-sub-menu key="config" title="配置管理">
          <template #icon><setting-outlined /></template>
          <a-menu-item key="/versions">版本管理</a-menu-item>
          <a-menu-item key="/version-mappings">版本映射</a-menu-item>
          <a-menu-item key="/type-mappings">类型映射</a-menu-item>
          <a-menu-item key="/global-type-replacements">全局类型替换</a-menu-item>
          <a-menu-item key="/nesting-rules">嵌套规则</a-menu-item>
          <a-menu-item key="/block-injections">Block 注入</a-menu-item>
        </a-sub-menu>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header style="background: #fff; padding: 0 16px; display: flex; align-items: center;">
        <h3 style="margin: 0;">{{ currentTitle }}</h3>
      </a-layout-header>
      <a-layout-content style="margin: 16px;">
        <div style="padding: 24px; background: #fff; min-height: 360px; border-radius: 8px;">
          <router-view />
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { SwapOutlined, SettingOutlined } from '@ant-design/icons-vue'

const router = useRouter()
const route = useRoute()
const collapsed = ref(false)
const selectedKeys = ref<string[]>([route.path])

const currentTitle = computed(() => {
  return (route.meta?.title as string) || '模板转换'
})

watch(() => route.path, (newPath) => {
  selectedKeys.value = [newPath]
})

const onMenuClick = ({ key }: { key: string }) => {
  router.push(key)
}
</script>

<style scoped>
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.logo h2 {
  margin: 0;
  color: #fff;
  font-size: 18px;
}
</style>
