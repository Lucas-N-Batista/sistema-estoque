<template>
  <div style="background-color: white; min-height: 100vh; padding: 40px 20px;">
    <!-- Header da Página -->
    <div style="text-align: center; margin-bottom: 40px;">
      <h1 style="font-size: 3rem; font-weight: bold; color: black; margin-bottom: 15px;">
        Matérias-Primas
      </h1>
      <p style="color: #666; font-size: 1.2rem;">
        Gerencie o estoque de matérias-primas da sua fábrica
      </p>
    </div>
    <!-- Botão Adicionar -->
    <div style="text-align: center; margin-bottom: 40px;">
      <button 
        @click="showCreateModal = true"
        style="background-color: #9ca3af; color: white; padding: 15px 30px; border: 1px solid #6b7280; border-radius: 8px; font-weight: 600; cursor: pointer; font-size: 1rem;"
        @mouseover="$event.target.style.backgroundColor = '#6b7280'"
        @mouseout="$event.target.style.backgroundColor = '#9ca3af'"
      >
        ➕ Nova Matéria-Prima
      </button>
    </div>

    <!-- Indicador de Carregamento -->
    <div v-if="loading" style="text-align: center; padding: 40px;">
      <div style="display: inline-block; width: 40px; height: 40px; border: 4px solid #f3f3f3; border-top: 4px solid #4a4a4a; border-radius: 50%; animation: spin 1s linear infinite;"></div>
      <p style="margin-top: 15px; color: #666;">Carregando matérias-primas...</p>
    </div>
    <!-- Mensagem de Erro -->
    <div v-if="error" style="background-color: #fee; border: 2px solid #fcc; border-radius: 8px; padding: 20px; margin-bottom: 30px; text-align: center;">
      <p style="color: #c33; font-weight: 600;">Erro: {{ error }}</p>
    </div>
    <!-- Tabela de Matérias-Primas -->
    <div v-if="!loading && rawMaterials.length > 0" style="max-width: 1000px; margin: 0 auto;">
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <table style="width: 100%; border-collapse: collapse;">
          <thead style="background-color: #f8f8f8;">
            <tr>
              <th style="padding: 20px; text-align: left; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Código</th>
              <th style="padding: 20px; text-align: left; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Nome</th>
              <th style="padding: 20px; text-align: center; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Estoque</th>
              <th style="padding: 20px; text-align: center; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Unidade</th>
              <th style="padding: 20px; text-align: center; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in rawMaterials" :key="item.id" style="border-bottom: 1px solid #f0f0f0;" @mouseover="$event.target.style.backgroundColor = '#f9f9f9'" @mouseout="$event.target.style.backgroundColor = 'white'">
              <td style="padding: 20px; color: #333; font-weight: 600;">{{ item.code }}</td>
              <td style="padding: 20px; color: #333;">{{ item.name }}</td>
              <td style="padding: 20px; text-align: center; font-weight: bold;" :style="item.quantityInStock < 10 ? 'color: #e53e3e;' : 'color: #333;'">
                {{ item.quantityInStock }}
              </td>
              <td style="padding: 20px; color: #666; text-align: center;">{{ item.unit }}</td>
              <td style="padding: 20px; text-align: center;">
                <button 
                  @click="editItem(item)"
                  style="background-color: #f0f0f0; color: black; padding: 8px 16px; border: 2px solid #ddd; border-radius: 5px; margin-right: 10px; cursor: pointer; font-size: 0.9rem; font-weight: 600;"
                  @mouseover="$event.target.style.backgroundColor = '#e0e0e0'; $event.target.style.color = 'black'"
                  @mouseout="$event.target.style.backgroundColor = '#f0f0f0'; $event.target.style.color = 'black'"
                >
                  Editar
                </button>
                <button 
                  @click="deleteItem(item.id)"
                  style="background-color: #ffe6e6; color: black; padding: 8px 16px; border: 2px solid #ffcccc; border-radius: 5px; cursor: pointer; font-size: 0.9rem; font-weight: 600;"
                  @mouseover="$event.target.style.backgroundColor = '#ffcccc'; $event.target.style.color = 'black'"
                  @mouseout="$event.target.style.backgroundColor = '#ffe6e6'; $event.target.style.color = 'black'"
                >
                  Excluir
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <!-- Estado Vazio -->
    <div v-if="!loading && rawMaterials.length === 0" style="text-align: center; padding: 60px 20px;">
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; padding: 40px; max-width: 500px; margin: 0 auto; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <h3 style="color: #333; font-size: 1.5rem; margin-bottom: 15px;">Nenhuma matéria-prima cadastrada</h3>
        <p style="color: #666; margin-bottom: 30px;">Comece criando sua primeira matéria-prima.</p>
        <button 
          @click="showCreateModal = true"
          style="background-color: #9ca3af; color: white; padding: 15px 30px; border: 1px solid #6b7280; border-radius: 8px; font-weight: 600; cursor: pointer; font-size: 1rem;"
          @mouseover="$event.target.style.backgroundColor = '#6b7280'"
          @mouseout="$event.target.style.backgroundColor = '#9ca3af'"
        >
          ➕ Criar primeira matéria-prima
        </button>
      </div>
    </div>
    <!-- Modal de Criação/Edição -->
    <div v-if="showCreateModal || showEditModal" style="position: fixed; top: 0; left: 0; width: 100%; height: 100%; background-color: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 1000;">
      <div style="background-color: white; border-radius: 10px; padding: 40px; width: 90%; max-width: 500px; box-shadow: 0 4px 20px rgba(0,0,0,0.3);">
        <h3 style="color: black; font-size: 2rem; font-weight: bold; margin-bottom: 30px; text-align: center;">
          {{ showCreateModal ? 'Nova Matéria-Prima' : 'Editar Matéria-Prima' }}
        </h3>
        
        <form @submit.prevent="submitForm">
          <div style="margin-bottom: 20px;">
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Código</label>
            <input 
              v-model="form.code" 
              type="text" 
              required 
              style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;"
              placeholder="Ex: FLOUR001"
            >
          </div>
          
          <div style="margin-bottom: 20px;">
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Nome</label>
            <input 
              v-model="form.name" 
              type="text" 
              required 
              style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;"
              placeholder="Ex: Farinha de Trigo"
            >
          </div>
          
          <div style="margin-bottom: 20px;">
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Quantidade em Estoque</label>
            <input 
              v-model.number="form.quantityInStock" 
              type="number" 
              step="0.001"
              min="0" 
              required 
              style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;"
              placeholder="Ex: 1000"
            >
          </div>
          
          <div style="margin-bottom: 30px;">
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Unidade</label>
            <select v-model="form.unit" required style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;">
              <option value="" disabled>Selecione...</option>
              <option value="kg">Quilograma (kg)</option>
              <option value="g">Grama (g)</option>
              <option value="l">Litro (l)</option>
              <option value="ml">Mililitro (ml)</option>
              <option value="un">Unidade (un)</option>
            </select>
          </div>
          
          <div style="display: flex; justify-content: center; gap: 15px;">
            <button 
              type="button" 
              @click="closeModal"
              style="background-color: #d1d5db; color: white; padding: 12px 24px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600;"
              @mouseover="$event.target.style.backgroundColor = '#9ca3af'"
              @mouseout="$event.target.style.backgroundColor = '#d1d5db'"
            >
              Cancelar
            </button>
            <button 
              type="submit"
              :disabled="submitting"
              style="background-color: #d1d5db; color: white; padding: 12px 24px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600;"
              @mouseover="!submitting && ($event.target.style.backgroundColor = '#9ca3af')"
              @mouseout="!submitting && ($event.target.style.backgroundColor = '#d1d5db')"
            >
              {{ submitting ? 'Salvando...' : 'Salvar' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRawMaterialsStore } from '@/stores/rawMaterials'

const store = useRawMaterialsStore()

const showCreateModal = ref(false)
const showEditModal = ref(false)
const submitting = ref(false)
const editingId = ref(null)

const form = ref({
  code: '',
  name: '',
  quantityInStock: 0,
  unit: ''
})

const rawMaterials = computed(() => store.rawMaterials)
const loading = computed(() => store.loading)
const error = computed(() => store.error)

const resetForm = () => {
  form.value = {
    code: '',
    name: '',
    quantityInStock: 0,
    unit: ''
  }
}

const closeModal = () => {
  showCreateModal.value = false
  showEditModal.value = false
  editingId.value = null
  resetForm()
}

const editItem = (item) => {
  form.value = { ...item }
  editingId.value = item.id
  showEditModal.value = true
}
const submitForm = async () => {
  submitting.value = true
  try {
    if (showCreateModal.value) {
      await store.createRawMaterial(form.value)
    } else {
      await store.updateRawMaterial(editingId.value, form.value)
    }
    closeModal()
  } catch (err) {
    console.error('Erro ao submeter formulário:', err)
    alert(`Erro: ${err.message || 'Ocorreu um erro ao salvar.'}`)
  } finally {
    submitting.value = false
  }
}

const deleteItem = async (id) => {
  if (confirm('Tem certeza que deseja excluir esta matéria-prima?')) {
    try {
      await store.deleteRawMaterial(id)
    } catch (err) {
      console.error('Erro ao deletar item:', err)
      alert(`Erro: ${err.message || 'Ocorreu um erro ao excluir.'}`)
    }
  }
}

onMounted(() => {
  store.fetchRawMaterials()
})
</script>

<style scoped>
@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>