## 📦 Sistema de Controle de Estoque com Otimização de Produção

Este projeto é um sistema completo para gerenciar o estoque de matérias-primas e produtos de uma fábrica, com uma funcionalidade chave de otimização de produção para maximizar o valor de venda com base no estoque atual. O sistema é dividido em um backend robusto construído com Spring Boot (Java) e um frontend interativo desenvolvido com Vue.js.

## ✨ Funcionalidades

### Backend (API REST)

- **Gestão de Matérias-Primas (CRUD):** Cadastro, visualização, edição e exclusão de matérias-primas (insumos) com controle de quantidade em estoque.
- **Gestão de Produtos (CRUD):** Cadastro, visualização, edição e exclusão de produtos finais, incluindo a definição de sua composição (quais matérias-primas e em que quantidade são necessárias para fabricar uma unidade).
- **Algoritmo de Otimização de Produção:** Uma API que analisa o estoque atual de matérias-primas e sugere quais produtos fabricar para obter o maior valor total de venda, resolvendo conflitos de matérias-primas.
- **Validação de Dados:** Validações robustas para garantir a integridade dos dados.
- **Tratamento Global de Exceções:** Respostas de erro padronizadas para facilitar a depuração.
- **Configuração de CORS:** Permite a comunicação segura com o frontend.

### Frontend (SPA Vue.js)

- **Interface de Usuário Limpa e Responsiva:** Design moderno com uma paleta de cores em tons de cinza, branco e preto, adaptável a diferentes tamanhos de tela.
- **Navegação Intuitiva:** Barra de navegação clara e cards na página inicial para acesso rápido às seções.
- **Páginas Dedicadas:**
  - **Home:** Visão geral e links para as principais funcionalidades.
  - **Matérias-Primas:** Interface para gerenciar o CRUD de matérias-primas.
  - **Produtos:** Interface para gerenciar o CRUD de produtos, incluindo a adição e edição de suas composições.
  - **Otimização:** Página para interagir com o algoritmo de otimização, exibindo os resultados de forma clara.
- **Gerenciamento de Estado:** Utiliza [![Ícone do site](https://app.adapta.one/_next/image?url=https%3A%2F%2Fwww.google.com%2Fs2%2Ffavicons%3Fdomain%3Dpinia.vuejs.org%26sz%3D16&w=32&q=75)pinia.vuejs.org](https://pinia.vuejs.org/) para um gerenciamento de estado eficiente.
- **Comunicação com API:** Integração completa com o backend usando [![Ícone do site](https://app.adapta.one/_next/image?url=https%3A%2F%2Fwww.google.com%2Fs2%2Ffavicons%3Fdomain%3Daxios-http.com%26sz%3D16&w=32&q=75)axios-http.com](https://axios-http.com/).

## ��️ Tecnologias Utilizadas

### Backend

- **Linguagem:** Java 21 (JDK)
- **Framework:** Spring Boot 3.2.1 (ou versão compatível com Java 21)
- **Gerenciador de Dependências:** Apache Maven 3.6+
- **Banco de Dados:** H2 Database (em memória, para desenvolvimento e testes)
- **ORM:** Spring Data JPA / Hibernate
- **Validação:** Spring Validation (Jakarta Bean Validation)

### Frontend

- **Framework:** Vue.js 3 (Composition API)
- **Build Tool:** Vite
- **Roteamento:** Vue Router 4
- **Gerenciamento de Estado:** Pinia
- **Requisições HTTP:** Axios
- **Estilização:** CSS inline e classes utilitárias (para um design minimalista)
- **Linguagem:** JavaScript
- **Ambiente de Execução:** Node.js v18.x (LTS)
- **Gerenciador de Pacotes:** npm v9.x

## ⚙️ Pré-requisitos

Antes de começar, certifique-se de ter as seguintes ferramentas instaladas em sua máquina:

- **Java Development Kit (JDK) 21:**
  - Verifique a instalação: `java -version`
- **Apache Maven 3.6+:**
  - Verifique a instalação: `mvn -version`
- **Node.js v18.x (LTS) e npm v9.x:**
  - Verifique a instalação: `node -v` e `npm -v`
- **Git:**
  - Verifique a instalação: `git -version`
- **(Opcional) VS Code com extensões Vue.js:** Para uma melhor experiência de desenvolvimento frontend (ex: "Vue - Official" ou "Vetur").

## 🚀 Como Rodar a Aplicação

Siga estes passos para configurar e executar o projeto em sua máquina local.

### 1. Clonar o Repositório

Abra seu terminal e clone o repositório do GitHub:

```
bashCopiargit clone https://github.com/SEU_USUARIO/sistema-estoque.git
cd sistema-estoque
```

**Nota:** Substitua `SEU_USUARIO` pelo seu nome de usuário do GitHub.

### 2. Configurar e Rodar o Backend

Abra um novo terminal e siga estes passos:

```
bashCopiar# Navegue até o diretório do backend
cd backend

# Limpe e compile o projeto, instalando as dependências
mvn clean install

# Inicie a aplicação Spring Boot
mvn spring-boot:run
```

Aguarde até que o terminal exiba mensagens como:

```
Tomcat started on port 8080 (http) with context path '/api'
Started SistemaEstoqueApplication in X.XXX seconds
```

Isso indica que o backend está ativo e acessível em `http://localhost:8080/api`. Mantenha este terminal aberto.

### 3. Configurar e Rodar o Frontend

Abra um segundo terminal (separado do backend) e siga estes passos:

```
bashCopiar# Navegue até o diretório do frontend
cd frontend

# Instale as dependências do Node.js
npm install

# Inicie o servidor de desenvolvimento do Vue.js
npm run dev
```

Aguarde até que o terminal exiba mensagens como:

```
VITE vX.X.X ready in XXX ms
➜ Local: http://localhost:5173/
```

Isso indica que o frontend está ativo e acessível na URL local fornecida (geralmente `http://localhost:5173/` ou `http://localhost:5174/`). Mantenha este terminal aberto.

## 💻 Como Usar a Aplicação

Com o backend e o frontend rodando, abra seu navegador e acesse a URL do frontend: `http://localhost:5173/` (ou a porta que seu terminal indicou).

### 1. Página Inicial (Home)

Você verá três seções principais: "Matérias-Primas", "Produtos" e "Otimização de Produção". Clique nos botões "Gerenciar" ou "Calcular" para navegar entre as funcionalidades.

### 2. Gestão de Matérias-Primas

Navegue para a página de **Matérias-Primas**.

- **Criar:** Clique em "➕ Nova Matéria-Prima", preencha o formulário (Código, Nome, Quantidade em Estoque, Unidade) e clique em "Salvar".
  - **Exemplo:**
    - Código: `FLOUR001`
    - Nome: `Farinha de Trigo`
    - Quantidade em Estoque: `1000`
    - Unidade: `kg`
- **Visualizar:** As matérias-primas cadastradas aparecerão em uma tabela.
- **Editar:** Clique em "Editar" ao lado de um item, altere os dados no modal e salve.
- **Excluir:** Clique em "Excluir" e confirme a operação.

### 3. Gestão de Produtos

Navegue para a página de **Produtos**.

- **Criar:** Clique em "➕ Novo Produto", preencha os dados básicos (Código, Nome, Preço de Venda).
  - Na seção "Composição do Produto", clique em "➕ Adicionar Item" para adicionar matérias-primas. Selecione uma matéria-prima existente e informe a quantidade necessária. Você pode adicionar múltiplos itens.
  - Clique em "Salvar".
  - **Exemplo:**
    - Código: `BREAD001`
    - Nome: `Pão Francês`
    - Preço de Venda: `0.50`
    - **Composição:**
      - Farinha de Trigo: `0.1`
      - Açúcar Cristal: `0.01`
- **Visualizar:** Os produtos aparecerão em uma tabela.
- **Editar:** Clique em "Editar". **Atenção:** Na edição, você pode alterar apenas o código, nome e preço. Para modificar a composição, você precisará excluir o produto e criá-lo novamente com a nova composição.
- **Excluir:** Clique em "Excluir" e confirme.

### 4. Otimização de Produção

Navegue para a página de **Otimização**.

- **Calcular:** Selecione um "Produto" na lista e informe uma "Quantidade" desejada.
- Clique em "🚀 Calcular".
- O sistema exibirá um resumo da produção solicitada, as matérias-primas necessárias, o estoque atual e o status (suficiente/insuficiente), além de um resumo final da viabilidade da produção.

## 🐛 Solução de Problemas Comuns

- **Erros de CORS (403 Forbidden):** Certifique-se de que o backend foi reiniciado após a configuração do `CorsConfig.java`. Limpe o cache do navegador e faça um "Hard Refresh" (`Ctrl+Shift+R`).
- **"Failed to load response data" / Erros 500 no Frontend:** Verifique o terminal do backend para stack traces detalhados.
- **Frontend não atualiza:** Pare o servidor do frontend (`Ctrl + C`), limpe o cache do Vite (`rm -rf node_modules/.vite`), reinstale dependências (`npm install`) e rode novamente (`npm run dev`). Faça um "Hard Refresh" no navegador.

## 🤝 Contribuição

Sinta-se à vontade para propor melhorias, reportar bugs ou contribuir com o código.

## 📄 Licença

Este projeto está licenciado sob a licença 

[![Ícone do site](https://app.adapta.one/_next/image?url=https%3A%2F%2Fwww.google.com%2Fs2%2Ffavicons%3Fdomain%3Dopensource.org%26sz%3D16&w=32&q=75)opensource.org](https://opensource.org/licenses/MIT)

.