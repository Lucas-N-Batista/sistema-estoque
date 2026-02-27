<template>
  <div style="background-color: white; min-height: 100vh; padding: 40px 20px;">
    <!-- Título Centralizado -->
    <div style="text-align: center; margin-bottom: 60px;">
      <h1 style="font-size: 3rem; font-weight: bold; color: black; margin-bottom: 20px;">
        Bem-vindo ao Estoque+
      </h1>
    </div>
    
    <!-- Seções Verticais - Uma embaixo da outra -->
    <div style="max-width: 800px; margin: 0 auto;">
      
      <!-- 1° Seção: Matérias-Primas -->
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; padding: 40px; margin-bottom: 30px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <h2 style="font-size: 2rem; font-weight: bold; color: black; text-align: center; margin-bottom: 20px;">
          Matérias-Primas
        </h2>
        <p style="color: #333; text-align: center; font-size: 1.1rem; margin-bottom: 30px; line-height: 1.6;">
          Cadastre, visualize e gerencie o estoque de todas as matérias-primas utilizadas na sua fábrica.
        </p>
        <div style="text-align: center;">
          <router-link to="/raw-materials" style="background-color: #4a4a4a; color: white; padding: 15px 30px; text-decoration: none; border-radius: 8px; font-weight: 600; display: inline-block; transition: background-color 0.2s;">
            Gerenciar Matérias-Primas
          </router-link>
        </div>
      </div>

      <!-- 2° Seção: Produtos -->
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; padding: 40px; margin-bottom: 30px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <h2 style="font-size: 2rem; font-weight: bold; color: black; text-align: center; margin-bottom: 20px;">
          Produtos
        </h2>
        <p style="color: #333; text-align: center; font-size: 1.1rem; margin-bottom: 30px; line-height: 1.6;">
          Defina seus produtos finais, seus valores e as composições necessárias para fabricá-los.
        </p>
        <div style="text-align: center;">
          <router-link to="/products" style="background-color: #4a4a4a; color: white; padding: 15px 30px; text-decoration: none; border-radius: 8px; font-weight: 600; display: inline-block; transition: background-color 0.2s;">
            Gerenciar Produtos
          </router-link>
        </div>
      </div>

      <!-- 3° Seção: Otimização -->
      <div style="background-color: white; border: 2px solid #e5e5e5; border-radius: 10px; padding: 40px; margin-bottom: 30px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
        <h2 style="font-size: 2rem; font-weight: bold; color: black; text-align: center; margin-bottom: 20px;">
          Otimização de Produção
        </h2>
        <p style="color: #333; text-align: center; font-size: 1.1rem; margin-bottom: 30px; line-height: 1.6;">
          Utilize nosso algoritmo inteligente para calcular a produção ideal e maximizar seu lucro.
        </p>
        <div style="text-align: center;">
          <router-link to="/optimization" style="background-color: #4a4a4a; color: white; padding: 15px 30px; text-decoration: none; border-radius: 8px; font-weight: 600; display: inline-block; transition: background-color 0.2s;">
            Calcular Otimização
          </router-link>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
// Layout simples e direto
</script>