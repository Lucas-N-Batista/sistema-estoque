import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import './style.css' // Importa o CSS global (Tailwind)

// Importar todas as páginas Vue.js
import Home from './views/Home.vue'
import RawMaterials from './views/RawMaterials.vue'
import Products from './views/Products.vue'
import Optimization from './views/Optimization.vue'

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/raw-materials', name: 'RawMaterials', component: RawMaterials },
  { path: '/products', name: 'Products', component: Products },
  { path: '/optimization', name: 'Optimization', component: Optimization },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

const pinia = createPinia() // Inicializa Pinia

const app = createApp(App)
app.use(pinia) // Usa Pinia na aplicação
app.use(router) // Usa Vue Router na aplicação
app.mount('#app')
