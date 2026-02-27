<template>
  <nav style="background-color: #4a4a4a; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
    <div style="max-width: 1200px; margin: 0 auto; padding: 0 20px;">
      <div style="display: flex; align-items: center; justify-content: space-between; height: 64px;">
        <div style="display: flex; align-items: center;">
          <router-link to="/" style="color: white; font-size: 1.5rem; font-weight: bold; text-decoration: none;">
            Estoque+
          </router-link>
          <div style="margin-left: 40px; display: flex; gap: 20px;">
            <router-link 
              v-for="item in navigation" 
              :key="item.name" 
              :to="item.href" 
              :style="[
                'color: white; text-decoration: none; padding: 8px 16px; border-radius: 6px; transition: background-color 0.2s;',
                $route.path === item.href ? 'background-color: #333;' : ''
              ]"
              @mouseover="$event.target.style.backgroundColor = '#666'"
              @mouseout="$event.target.style.backgroundColor = $route.path === item.href ? '#333' : 'transparent'"
            >
              {{ item.name }}
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref } from 'vue'

const navigation = [
  { name: 'Home', href: '/' },
  { name: 'Matérias-Primas', href: '/raw-materials' },
  { name: 'Produtos', href: '/products' },
  { name: 'Otimização', href: '/optimization' },
]

const mobileMenuOpen = ref(false)
</script>