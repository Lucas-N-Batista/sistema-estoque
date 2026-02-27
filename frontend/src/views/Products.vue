<template>
  <div style="background-color: white; min-height: 100vh; padding: 40px 20px;">
    <!-- Header da Página -->
    <div style="text-align: center; margin-bottom: 40px;">
      <h1 style="font-size: 3rem; font-weight: bold; color: black; margin-bottom: 15px;">
        Produtos
      </h1>
      <p style="color: #666; font-size: 1.2rem;">
        Gerencie os produtos finais da sua fábrica
      </p>
    </div>

    <!-- Botão Adicionar -->
    <div style="text-align: center; margin-bottom: 40px;">
      <button 
        @click="showCreateModal = true"
        style="background-color: #d1d5db; color: white; padding: 15px 30px; border: none; border-radius: 8px; cursor: pointer; font-weight: 600; font-size: 1rem;"
        @mouseover="$event.target.style.backgroundColor = '#9ca3af'"
        @mouseout="$event.target.style.backgroundColor = '#d1d5db'"
      >
        ➕ Novo Produto
      </button>
    </div>

    <!-- Indicador de Carregamento -->
    <div v-if="loading" style="text-align: center; padding: 40px;">
      <div style="display: inline-block; width: 40px; height: 40px; border: 4px solid #f3f3f3; border-top: 4px solid #4a4a4a; border-radius: 50%; animation: spin 1s linear infinite;"></div>
      <p style="margin-top: 15px; color: #666;">Carregando produtos...</p>
    </div>

    <!-- Mensagem de Erro -->
    <div v-if="error" style="background-color: #fee; border: 2px solid #fcc; border-radius: 8px; padding: 20px; margin-bottom: 30px; text-align: center;">
      <p style="color: #c33; font-weight: 600;">Erro: {{ error }}</p>
    </div>

    <!-- Tabela de Produtos -->
    <div v-if="!loading && products.length > 0" style="max-width: 1200px; margin: 0 auto;">
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <table style="width: 100%; border-collapse: collapse;">
          <thead style="background-color: #f8f8f8;">
            <tr>
              <th style="padding: 20px; text-align: left; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Código</th>
              <th style="padding: 20px; text-align: left; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Nome</th>
              <th style="padding: 20px; text-align: center; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Preço de Venda</th>
              <th style="padding: 20px; text-align: center; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Composição</th>
              <th style="padding: 20px; text-align: center; font-weight: bold; color: #333; border-bottom: 2px solid #e5e5e5;">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="product in products" :key="product.id" style="border-bottom: 1px solid #f0f0f0;" @mouseover="$event.target.style.backgroundColor = '#f9f9f9'" @mouseout="$event.target.style.backgroundColor = 'white'">
              <td style="padding: 20px; color: #333; font-weight: 600;">{{ product.code }}</td>
              <td style="padding: 20px; color: #333;">{{ product.name }}</td>
              <td style="padding: 20px; text-align: center; font-weight: bold; color: #16a34a;">
                R$ {{ (product.salePrice || product.value || 0).toFixed(2) }}
              </td>
              <td style="padding: 20px; text-align: center; color: #666;">
                <span v-if="product.compositions && product.compositions.length > 0">
                  {{ product.compositions.length }} item(s)
                </span>
                <span v-else style="color: #e53e3e;">Sem composição</span>
              </td>
              <td style="padding: 20px; text-align: center;">
                <button 
                  @click="editProduct(product)"
                  style="background-color: #d1d5db; color: white; padding: 8px 16px; border: none; border-radius: 5px; margin-right: 10px; cursor: pointer; font-size: 0.9rem; font-weight: 600;"
                  @mouseover="$event.target.style.backgroundColor = '#9ca3af'"
                  @mouseout="$event.target.style.backgroundColor = '#d1d5db'"
                >
                  Editar
                </button>
                <button 
                  @click="deleteProduct(product.id)"
                  style="background-color: #d1d5db; color: white; padding: 8px 16px; border: none; border-radius: 5px; cursor: pointer; font-size: 0.9rem; font-weight: 600;"
                  @mouseover="$event.target.style.backgroundColor = '#9ca3af'"
                  @mouseout="$event.target.style.backgroundColor = '#d1d5db'"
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
    <div v-if="!loading && products.length === 0" style="text-align: center; padding: 60px 20px;">
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; padding: 40px; max-width: 500px; margin: 0 auto; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <h3 style="color: #333; font-size: 1.5rem; margin-bottom: 15px;">Nenhum produto cadastrado</h3>
        <p style="color: #666; margin-bottom: 30px;">Comece criando seu primeiro produto.</p>
        <button 
          @click="showCreateModal = true"
          style="background-color: #d1d5db; color: white; padding: 15px 30px; border: none; border-radius: 8px; cursor: pointer; font-weight: 600; font-size: 1rem;"
          @mouseover="$event.target.style.backgroundColor = '#9ca3af'"
          @mouseout="$event.target.style.backgroundColor = '#d1d5db'"
        >
          ➕ Criar primeiro produto
        </button>
      </div>
    </div>

    <!-- Modal de Criação/Edição -->
    <div v-if="showCreateModal || showEditModal" style="position: fixed; top: 0; left: 0; width: 100%; height: 100%; background-color: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 1000;">
      <div style="background-color: white; border-radius: 10px; padding: 40px; width: 90%; max-width: 600px; box-shadow: 0 4px 20px rgba(0,0,0,0.3); max-height: 90vh; overflow-y: auto;">
        <h3 style="color: black; font-size: 2rem; font-weight: bold; margin-bottom: 30px; text-align: center;">
          {{ showCreateModal ? 'Novo Produto' : 'Editar Produto' }}
        </h3>

        <!-- Aviso para edição -->
        <div v-if="showEditModal" style="background-color: #fff3cd; border: 2px solid #ffecb5; border-radius: 6px; padding: 15px; margin-bottom: 20px; text-align: center;">
          <p style="color: #856404; margin: 0; font-weight: 600;">
            ⚠️ Na edição você pode alterar apenas código, nome e preço. Para modificar composição, exclua e crie um novo produto.
          </p>
        </div>
        
        <form @submit.prevent="submitForm">
          <div style="margin-bottom: 20px;">
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Código</label>
            <input 
              v-model="form.code" 
              type="text" 
              required 
              style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;"
              placeholder="Ex: BREAD001"
            >
          </div>
          
          <div style="margin-bottom: 20px;">
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Nome</label>
            <input 
              v-model="form.name" 
              type="text" 
              required 
              style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;"
              placeholder="Ex: Pão Francês"
            >
          </div>
          
          <div style="margin-bottom: 20px;">
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Preço de Venda (R$)</label>
            <input 
              v-model.number="form.salePrice" 
              type="number" 
              step="0.01"
              min="0" 
              required 
              style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;"
              placeholder="Ex: 5.50"
            >
          </div>

          <!-- Seção de Composição (apenas para criação) -->
          <div v-if="showCreateModal" style="margin-bottom: 30px;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
              <label style="color: #333; font-weight: 600;">Composição do Produto</label>
              <button 
                type="button"
                @click="addCompositionItem"
                style="background-color: #d1d5db; color: white; padding: 8px 16px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; font-size: 0.9rem;"
                @mouseover="$event.target.style.backgroundColor = '#9ca3af'"
                @mouseout="$event.target.style.backgroundColor = '#d1d5db'"
              >
                ➕ Adicionar Item
              </button>
            </div>

            <div v-if="form.composition.length === 0" style="text-align: center; padding: 20px; background-color: #f9f9f9; border-radius: 6px; color: #666;">
              Nenhum item na composição. Clique em "Adicionar Item" para começar.
            </div>

            <div v-for="(item, index) in form.composition" :key="index" style="display: flex; gap: 10px; align-items: end; margin-bottom: 15px; padding: 15px; background-color: #f9f9f9; border-radius: 6px;">
              <div style="flex: 1;">
                <label style="display: block; color: #333; font-weight: 600; margin-bottom: 5px; font-size: 0.9rem;">Matéria-Prima</label>
                <select 
                  v-model="item.rawMaterialId" 
                  required 
                  style="width: 100%; padding: 10px; border: 2px solid #e5e5e5; border-radius: 4px; font-size: 0.9rem;"
                >
                  <option value="" disabled>Selecione...</option>
                  <option v-for="rawMaterial in rawMaterials" :key="rawMaterial.id" :value="rawMaterial.id">
                    {{ rawMaterial.name }} ({{ rawMaterial.code }})
                  </option>
                </select>
              </div>
              <div style="flex: 0 0 120px;">
                <label style="display: block; color: #333; font-weight: 600; margin-bottom: 5px; font-size: 0.9rem;">Quantidade</label>
                <input 
                  v-model.number="item.quantity" 
                  type="number" 
                  step="0.001"
                  min="0.001" 
                  required 
                  style="width: 100%; padding: 10px; border: 2px solid #e5e5e5; border-radius: 4px; font-size: 0.9rem;"
                  placeholder="1.0"
                >
              </div>
              <button 
                type="button"
                @click="removeCompositionItem(index)"
                style="background-color: #e53e3e; color: white; padding: 10px; border: none; border-radius: 4px; cursor: pointer; font-size: 0.9rem;"
                @mouseover="$event.target.style.backgroundColor = '#c53030'"
                @mouseout="$event.target.style.backgroundColor = '#e53e3e'"
              >
                🗑️
              </button>
            </div>
          </div>

          <!-- Composição atual (somente leitura) na edição -->
          <div v-if="showEditModal && form.composition.length > 0" style="margin-bottom: 30px;">
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 15px;">Composição Atual (somente visualização)</label>
            <div v-for="(item, index) in form.composition" :key="index" style="display: flex; gap: 10px; align-items: center; margin-bottom: 10px; padding: 15px; background-color: #f8f9fa; border: 2px solid #e9ecef; border-radius: 6px;">
              <div style="flex: 1; color: #495057;">
                <strong>{{ getRawMaterialName(item.rawMaterialId) }}</strong>
              </div>
              <div style="color: #495057;">
                Quantidade: <strong>{{ item.quantity }}</strong>
              </div>
            </div>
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
              :disabled="submitting || (showCreateModal && form.composition.length === 0)"
              style="background-color: #d1d5db; color: white; padding: 12px 24px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600;"
              @mouseover="!submitting && !(showCreateModal && form.composition.length === 0) && ($event.target.style.backgroundColor = '#9ca3af')"
              @mouseout="!submitting && !(showCreateModal && form.composition.length === 0) && ($event.target.style.backgroundColor = '#d1d5db')"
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
import { useProductsStore } from '@/stores/products'
import { useRawMaterialsStore } from '@/stores/rawMaterials'

const productsStore = useProductsStore()
const rawMaterialsStore = useRawMaterialsStore()

const showCreateModal = ref(false)
const showEditModal = ref(false)
const submitting = ref(false)
const editingId = ref(null)

const form = ref({
  code: '',
  name: '',
  salePrice: 0,
  composition: []
})

const products = computed(() => productsStore.products)
const rawMaterials = computed(() => rawMaterialsStore.rawMaterials)
const loading = computed(() => productsStore.loading)
const error = computed(() => productsStore.error)

const resetForm = () => {
  form.value = {
    code: '',
    name: '',
    salePrice: 0,
    composition: []
  }
}

const closeModal = () => {
  showCreateModal.value = false
  showEditModal.value = false
  editingId.value = null
  resetForm()
}

const editProduct = (product) => {
  form.value = { 
    ...product,
    composition: product.compositions ? product.compositions.map(comp => ({
      rawMaterialId: comp.rawMaterialId,
      quantity: comp.quantityNeeded || comp.quantity
    })) : []
  }
  editingId.value = product.id
  showEditModal.value = true
}

const addCompositionItem = () => {
  form.value.composition.push({
    rawMaterialId: '',
    quantity: 1
  })
}

const removeCompositionItem = (index) => {
  form.value.composition.splice(index, 1)
}

const getRawMaterialName = (id) => {
  const rawMaterial = rawMaterials.value.find(rm => rm.id === id)
  return rawMaterial ? `${rawMaterial.name} (${rawMaterial.code})` : 'Matéria-Prima não encontrada'
}

const submitForm = async () => {
  submitting.value = true
  try {
    if (showCreateModal.value) {
      // Validação para criação
      if (form.value.composition.length === 0) {
        alert('O produto deve ter pelo menos um item na composição!')
        return
      }

      // Validar se todos os itens da composição estão preenchidos
      for (let i = 0; i < form.value.composition.length; i++) {
        const item = form.value.composition[i]
        if (!item.rawMaterialId || !item.quantity || item.quantity <= 0) {
          alert(`Item ${i + 1} da composição está incompleto!`)
          return
        }
      }

      // Para CRIAÇÃO: incluir compositions
      const productData = {
        code: form.value.code,
        name: form.value.name,
        salePrice: Number(form.value.salePrice),
        value: Number(form.value.salePrice), // ← Campo obrigatório para o backend
        compositions: form.value.composition.map(item => ({
          rawMaterialId: item.rawMaterialId,
          quantityNeeded: Number(item.quantity)
        }))
      }
      
      console.log('Criando produto:', productData)
      await productsStore.createProduct(productData)
      
    } else {
      // Para EDIÇÃO: apenas dados básicos (SEM compositions)
      const productData = {
        code: form.value.code,
        name: form.value.name,
        salePrice: Number(form.value.salePrice),
        value: Number(form.value.salePrice) // ← Campo obrigatório para o backend
      }
      
      console.log('Atualizando produto (apenas dados básicos):', productData)
      await productsStore.updateProduct(editingId.value, productData)
    }
    
    closeModal()
  } catch (err) {
    console.error('Erro ao submeter formulário:', err)
    
    if (err.response?.data?.validationErrors) {
      const errors = err.response.data.validationErrors
      let errorMessage = 'Erros de validação:\n'
      for (const [field, message] of Object.entries(errors)) {
        errorMessage += `- ${field}: ${message}\n`
      }
      alert(errorMessage)
    } else {
      alert(`Erro: ${err.response?.data?.message || err.message || 'Ocorreu um erro ao salvar.'}`)
    }
  } finally {
    submitting.value = false
  }
}

const deleteProduct = async (id) => {
  if (confirm('Tem certeza que deseja excluir este produto?')) {
    try {
      await productsStore.deleteProduct(id)
    } catch (err) {
      console.error('Erro ao deletar produto:', err)
      alert(`Erro: ${err.response?.data?.message || err.message || 'Ocorreu um erro ao excluir.'}`)
    }
  }
}

onMounted(() => {
  productsStore.fetchProducts().then(() => {
    console.log('Produtos carregados:', products.value) // ← Debug temporário
  })
  rawMaterialsStore.fetchRawMaterials()
})
</script>

<style scoped>
@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>