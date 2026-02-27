<template>
  <div style="background-color: white; min-height: 100vh; padding: 40px 20px;">
    <!-- Header da Página -->
    <div style="text-align: center; margin-bottom: 40px;">
      <h1 style="font-size: 3rem; font-weight: bold; color: black; margin-bottom: 15px;">
        Otimização de Produção
      </h1>
      <p style="color: #666; font-size: 1.2rem;">
        Calcule a quantidade ideal de matérias-primas necessárias
      </p>
    </div>
    <!-- Formulário de Demanda -->
    <div style="max-width: 800px; margin: 0 auto 40px auto;">
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; padding: 30px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <h3 style="color: #333; font-size: 1.5rem; margin-bottom: 25px; text-align: center;">
          Definir Demanda de Produção
        </h3>
        
        <div style="display: grid; grid-template-columns: 2fr 1fr auto; gap: 20px; align-items: end;">
          <div>
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Produto</label>
            <select 
              v-model="demandData.productId" 
              style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;"
            >
              <option value="" disabled>Selecione um produto...</option>
              <option v-for="product in products" :key="product.id" :value="product.id">
                {{ product.name }} ({{ product.code }})
              </option>
            </select>
          </div>
          
          <div>
            <label style="display: block; color: #333; font-weight: 600; margin-bottom: 8px;">Quantidade</label>
            <input 
              v-model.number="demandData.quantity" 
              type="number" 
              min="1" 
              style="width: 100%; padding: 12px; border: 2px solid #e5e5e5; border-radius: 6px; font-size: 1rem;"
              placeholder="Ex: 100"
            >
          </div>
          
          <button 
            @click="calculateOptimization"
            :disabled="calculating || !demandData.productId || !demandData.quantity"
            style="background-color: #d1d5db; color: white; padding: 12px 24px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; font-size: 1rem; height: 48px;"
            @mouseover="!calculating && demandData.productId && demandData.quantity && ($event.target.style.backgroundColor = '#9ca3af')"
            @mouseout="!calculating && demandData.productId && demandData.quantity && ($event.target.style.backgroundColor = '#d1d5db')"
          >
            {{ calculating ? '�� Calculando...' : '🚀 Calcular' }}
          </button>
        </div>
      </div>
    </div>
    <!-- Indicador de Carregamento -->
    <div v-if="calculating" style="text-align: center; padding: 40px;">
      <div style="display: inline-block; width: 40px; height: 40px; border: 4px solid #f3f3f3; border-top: 4px solid #4a4a4a; border-radius: 50%; animation: spin 1s linear infinite;"></div>
      <p style="margin-top: 15px; color: #666;">Otimizando produção...</p>
    </div>

    <!-- Mensagem de Erro -->
    <div v-if="error" style="background-color: #fee; border: 2px solid #fcc; border-radius: 8px; padding: 20px; margin-bottom: 30px; text-align: center; max-width: 800px; margin: 0 auto 30px auto;">
      <p style="color: #c33; font-weight: 600;">Erro: {{ error }}</p>
    </div>
    <!-- Resultados da Otimização -->
    <div v-if="result && !calculating" style="max-width: 1000px; margin: 0 auto;">
      <!-- Informações do Produto Demandado -->
      <div style="background-color: #f8f9fa; border: 2px solid #e9ecef; border-radius: 10px; padding: 25px; margin-bottom: 30px; text-align: center;">
        <h3 style="color: #333; font-size: 1.3rem; margin-bottom: 10px;">Produção Solicitada</h3>
        <p style="color: #666; font-size: 1.1rem;">
          <strong>{{ getProductName(demandData.productId) }}</strong> - 
          Quantidade: <strong>{{ demandData.quantity }}</strong>
        </p>
        <p v-if="result.reason" style="color: #666; font-size: 1rem; margin-top: 10px;">
          {{ result.reason }}
        </p>
      </div>
      <!-- Resumo da Sugestão -->
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; padding: 25px; margin-bottom: 30px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); text-align: center;">
        <h3 style="color: #333; font-size: 1.5rem; margin-bottom: 15px;">Sugestão de Produção</h3>
        <p style="font-size: 1.8rem; font-weight: bold; color: black;">
          Produzir <span style="color: #16a34a;">{{ result.maxQuantityPossible }}</span> unidades de 
          <span style="color: #2563eb;">{{ result.productName }}</span>
        </p>
        <p style="color: #666; font-size: 1.1rem; margin-top: 10px;">
          Valor Total Estimado: <span style="font-weight: bold; color: #16a34a;">R$ {{ result.totalValue?.toFixed(2) || '0.00' }}</span>
        </p>
      </div>

      <!-- Lista de Matérias-Primas Necessárias -->
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <div style="background-color: #f8f8f8; padding: 20px; border-bottom: 2px solid #e5e5e5;">
          <h3 style="color: #333; font-size: 1.5rem; margin: 0; text-align: center;">
            Matérias-Primas Utilizadas
          </h3>
        </div>
        
        <div v-if="result.materialsUsed && result.materialsUsed.length > 0">
          <table style="width: 100%; border-collapse: collapse;">
            <thead style="background-color: #f8f8f8;">
              <tr>
                <th style="padding: 15px; text-align: left; font-weight: bold; color: #333; border-bottom: 1px solid #e5e5e5;">Matéria-Prima</th>
                <th style="padding: 15px; text-align: center; font-weight: bold; color: #333; border-bottom: 1px solid #e5e5e5;">Código</th>
                <th style="padding: 15px; text-align: center; font-weight: bold; color: #333; border-bottom: 1px solid #e5e5e5;">Qtd. Utilizada</th>
                <th style="padding: 15px; text-align: center; font-weight: bold; color: #333; border-bottom: 1px solid #e5e5e5;">Estoque Restante</th>
                <th style="padding: 15px; text-align: center; font-weight: bold; color: #333; border-bottom: 1px solid #e5e5e5;">Status</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="mat in result.materialsUsed" :key="mat.rawMaterialId" style="border-bottom: 1px solid #f0f0f0;" @mouseover="$event.target.style.backgroundColor = '#f9f9f9'" @mouseout="$event.target.style.backgroundColor = 'white'">
                <td style="padding: 15px; color: #333; font-weight: 600;">
                  {{ mat.rawMaterialName }}
                </td>
                <td style="padding: 15px; text-align: center; color: #666;">
                  {{ mat.rawMaterialCode }}
                </td>
                <td style="padding: 15px; text-align: center; font-weight: bold; color: #dc2626;">
                  {{ mat.quantityUsed?.toFixed(3) || 0 }} {{ mat.unit }}
                </td>
                <td style="padding: 15px; text-align: center; font-weight: bold;" :style="(mat.quantityRemaining || 0) < 10 ? 'color: #dc2626;' : 'color: #16a34a;'">
                  {{ mat.quantityRemaining?.toFixed(3) || 0 }} {{ mat.unit }}
                </td>
                <td style="padding: 15px; text-align: center;">
                  <span v-if="(mat.quantityRemaining || 0) >= 0" style="background-color: #d4edda; color: #155724; padding: 4px 8px; border-radius: 4px; font-size: 0.9rem; font-weight: 600;">
                    ✅ Suficiente
                  </span>
                  <span v-else style="background-color: #f8d7da; color: #721c24; padding: 4px 8px; border-radius: 4px; font-size: 0.9rem; font-weight: 600;">
                    ⚠️ Insuficiente
                  </span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <div v-else style="padding: 40px; text-align: center; color: #666;">
          <p>Nenhuma matéria-prima utilizada nos resultados.</p>
        </div>
      </div>
    </div>
    <!-- Estado Inicial -->
    <div v-if="!result && !calculating && !error" style="text-align: center; padding: 60px 20px;">
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; padding: 40px; max-width: 500px; margin: 0 auto; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <h3 style="color: #333; font-size: 1.5rem; margin-bottom: 15px;">Pronto para Otimizar</h3>
        <p style="color: #666; margin-bottom: 20px;">
          Selecione um produto e quantidade para calcular as matérias-primas necessárias.
        </p>
        <div style="color: #999; font-size: 0.9rem;">
          💡 Dica: Certifique-se de que o produto possui composição definida
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted, computed } from 'vue'
import { useOptimizationStore } from '@/stores/optimization'
import { useProductsStore } from '@/stores/products'
import { useRawMaterialsStore } from '@/stores/rawMaterials'

const optimizationStore = useOptimizationStore()
const productsStore = useProductsStore()
const rawMaterialsStore = useRawMaterialsStore()

const calculating = ref(false)
const demandData = ref({
  productId: '',
  quantity: 1
})

const result = computed(() => optimizationStore.result)
const error = computed(() => optimizationStore.error)
const products = computed(() => productsStore.products)
const rawMaterials = computed(() => rawMaterialsStore.rawMaterials)

const getProductName = (productId) => {
  const product = products.value.find(p => p.id === productId)
  return product ? product.name : 'Produto não encontrado'
}
const getRawMaterialName = (rawMaterialId) => {
  const rawMaterial = rawMaterials.value.find(rm => rm.id === rawMaterialId)
  return rawMaterial ? rawMaterial.name : 'Material não encontrado'
}

const getRawMaterialCode = (rawMaterialId) => {
  const rawMaterial = rawMaterials.value.find(rm => rm.id === rawMaterialId)
  return rawMaterial ? rawMaterial.code : 'N/A'
}

const calculateOptimization = async () => {
  // Validação básica
  if (!demandData.value.productId || !demandData.value.quantity || demandData.value.quantity <= 0) {
    alert('Por favor, selecione um produto e informe uma quantidade válida.')
    return
  }

  calculating.value = true
  try {
    // Log dos dados que estão sendo enviados
    console.log('Dados da demanda enviados:', {
      productId: demandData.value.productId,
      quantity: demandData.value.quantity
    })
    // Log dos produtos disponíveis
    console.log('Produtos disponíveis:', products.value)
    
    // Verificar se o produto selecionado tem composições
    const selectedProduct = products.value.find(p => p.id === demandData.value.productId)
    console.log('Produto selecionado:', selectedProduct)
    
    if (!selectedProduct) {
      alert('Produto não encontrado!')
      return
    }

    if (!selectedProduct.compositions || selectedProduct.compositions.length === 0) {
      alert('O produto selecionado não possui composição definida!')
      return
    }

    console.log('Composições do produto:', selectedProduct.compositions)

    const optimizationData = {
      productId: Number(demandData.value.productId),
      quantity: Number(demandData.value.quantity)
    }
    console.log('Enviando para otimização:', optimizationData)
    
    const result = await optimizationStore.calculateOptimization(optimizationData)
    console.log('Resultado da otimização:', result)
    
  } catch (err) {
    console.error('Erro detalhado:', err)
    alert(`Erro ao calcular otimização: ${err.response?.data?.message || err.message || 'Erro desconhecido'}`)
  } finally {
    calculating.value = false
  }
}

onMounted(() => {
  productsStore.fetchProducts()
  rawMaterialsStore.fetchRawMaterials()
})
</script>

<style scoped>
@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
