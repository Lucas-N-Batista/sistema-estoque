<template>
  <div class="min-h-screen bg-white">
    <Navbar />
    <main>
      <div class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        <slot></slot> 
      </div>
    </main>
  </div>
</template>

<script setup>
import Navbar from './Navbar.vue'
</script>
