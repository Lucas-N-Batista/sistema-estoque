import { defineStore } from 'pinia'
import api from '@/services/api'

export const useRawMaterialsStore = defineStore('rawMaterials', {
  state: () => ({
    rawMaterials: [],
    loading: false,
    error: null
  }),

  getters: {
    lowStockItems: (state) => {
      return state.rawMaterials.filter(item => item.quantityInStock < 10)
    },
    
    totalItems: (state) => state.rawMaterials.length
  },

  actions: {
    async fetchRawMaterials() {
      this.loading = true
      this.error = null
      try {
        const response = await api.get('/raw-materials')
        this.rawMaterials = response.data
      } catch (error) {
        this.error = error.message
      } finally {
        this.loading = false
      }
    },

    async createRawMaterial(rawMaterial) {
      try {
        const response = await api.post('/raw-materials', rawMaterial)
        this.rawMaterials.push(response.data)
        return response.data
      } catch (error) {
        this.error = error.message
        throw error
      }
    },

    async updateRawMaterial(id, rawMaterial) {
      try {
        const response = await api.put(`/raw-materials/${id}`, rawMaterial)
        const index = this.rawMaterials.findIndex(item => item.id === id)
        if (index !== -1) {
          this.rawMaterials[index] = response.data
        }
        return response.data
      } catch (error) {
        this.error = error.message
        throw error
      }
    },

    async deleteRawMaterial(id) {
      try {
        await api.delete(`/raw-materials/${id}`)
        this.rawMaterials = this.rawMaterials.filter(item => item.id !== id)
      } catch (error) {
        this.error = error.message
        throw error
      }
    }
  }
})
