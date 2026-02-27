import { defineStore } from 'pinia'
import api from '@/services/api'

export const useOptimizationStore = defineStore('optimization', {
  state: () => ({
    result: null,
    loading: false,
    error: null
  }),

  getters: {
    isLoading: (state) => state.loading,
    hasError: (state) => !!state.error,
    optimizationResult: (state) => state.result
  },
  actions: {
    async calculateOptimization(demandData) { // demandData agora é OptimizationRequestDto
      this.loading = true
      this.error = null
      
      try {
        console.log('Store - dados recebidos para /calculate-demand:', demandData)
        
        // MUDANÇA AQUI: Chamando o novo endpoint POST /production-optimization/calculate-demand
        const response = await api.post('/production-optimization/calculate-demand', demandData)
        console.log('Store - resposta do servidor:', response.data)
        
        this.result = response.data
        return response.data
      } catch (error) {
        console.error('Store - erro na requisição:', error)
        this.error = error.response?.data?.message || 'Erro ao calcular otimização'
        throw error
      } finally {
        this.loading = false
      }
    },

    clearResult() {
      this.result = null
      this.error = null
    },

    clearError() {
      this.error = null
    }
  }
})
