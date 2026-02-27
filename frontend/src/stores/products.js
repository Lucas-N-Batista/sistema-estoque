import { defineStore } from 'pinia'
import api from '@/services/api'

export const useProductsStore = defineStore('products', {
  state: () => ({
    products: [],
    loading: false,
    error: null
  }),

  actions: {
    async fetchProducts() {
      this.loading = true
      this.error = null
      try {
        // Busca produtos com suas composições
        const response = await api.get('/products?withCompositions=true')
        this.products = response.data
      } catch (error) {
        this.error = error.response?.data?.message || error.message
      } finally {
        this.loading = false
      }
    },

    async createProduct(product) {
      try {
        const response = await api.post('/products', product)
        this.products.push(response.data)
        return response.data
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      }
    },

    async updateProduct(id, product) {
      try {
        const response = await api.put(`/products/${id}`, product)
        const index = this.products.findIndex(item => item.id === id)
        if (index !== -1) {
          this.products[index] = response.data
        }
        return response.data
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      }
    },

    async deleteProduct(id) {
      try {
        await api.delete(`/products/${id}`)
        this.products = this.products.filter(item => item.id !== id)
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      }
    }
  }
})
