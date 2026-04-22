<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background:#001529">
      <div class="logo">收款系统</div>
      <el-menu router background-color="#001529" text-color="#ffffffa6"
        active-text-color="#ffffff" :default-active="$route.path">
        <el-menu-item index="/dashboard">
          <el-icon><DataLine /></el-icon>数据概览
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><List /></el-icon>订单管理
        </el-menu-item>
        <el-menu-item index="/products">
          <el-icon><Goods /></el-icon>商品管理
        </el-menu-item>
        <el-menu-item index="/card-keys">
          <el-icon><Key /></el-icon>卡密管理
        </el-menu-item>
        <el-menu-item index="/payment-codes">
          <el-icon><CreditCard /></el-icon>收款码管理
        </el-menu-item>
        <el-menu-item index="/notify-config">
          <el-icon><Bell /></el-icon>通知配置
        </el-menu-item>
        <el-menu-item v-if="store.isAdmin" index="/merchants">
          <el-icon><UserFilled /></el-icon>商户管理
        </el-menu-item>
        <el-menu-item index="/api-docs">
          <el-icon><Document /></el-icon>API 接入文档
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="background:#fff;border-bottom:1px solid #e8e8e8;display:flex;align-items:center;justify-content:flex-end;padding:0 24px">
        <el-dropdown @command="handleCommand">
          <span style="cursor:pointer;color:#303133">
            {{ store.displayName }} <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main style="background:#f0f2f5;padding:24px">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAdminStore } from '../store/admin'

const router = useRouter()
const store = useAdminStore()

function handleCommand(cmd) {
  if (cmd === 'logout') {
    store.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid #ffffff1a;
}
</style>
