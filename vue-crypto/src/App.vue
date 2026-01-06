<template>
  <div id="app">
    <header class="navbar">
      <div class="navbar-container">
        <!-- Logo -->
        <router-link to="/" class="navbar-logo">
          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="6" width="18" height="12" rx="2"></rect>
            <path d="M3 10h18"></path>
          </svg>
          <span>CryptoVault</span>
        </router-link>

        <!-- Navigation Desktop -->
        <nav class="navbar-nav">
          <router-link to="/" class="nav-link">Accueil</router-link>

          <router-link v-if="userRole==='USER'" to="/details" class="nav-link">
          Informations Crypto
          </router-link>

          <router-link v-if="userRole==='USER'" to="/prevision" class="nav-link">
          Module Prévision
        </router-link>
          
          <!-- Affiche "Connexion" si pas connecté -->
          <router-link v-if="!isUserLoggedIn" to="/login" class="nav-link">
            Connexion
          </router-link>
          
          <!-- Affiche "Déconnexion" si connecté -->
          <a v-if="isUserLoggedIn" href="#" class="nav-link" @click.prevent="handleLogout">
            Déconnexion
          </a>
        </nav>

        <!-- Mobile menu button -->
        <button class="mobile-menu-btn" @click="mobileMenuOpen = !mobileMenuOpen">
          <svg v-if="!mobileMenuOpen" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="3" y1="12" x2="21" y2="12"></line>
            <line x1="3" y1="6" x2="21" y2="6"></line>
            <line x1="3" y1="18" x2="21" y2="18"></line>
          </svg>
          <svg v-else xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>
      </div>

      <!-- Mobile menu -->
      <div class="mobile-menu" :class="{ 'mobile-menu-open': mobileMenuOpen }">
        <router-link to="/" class="mobile-link" @click="mobileMenuOpen = false">
          Accueil
        </router-link>
        <router-link v-if="userRole==='USER'" to="/details" class="mobile-link" @click="mobileMenuOpen = false">
          Informations Crypto
        </router-link>
        <router-link v-if="userRole==='USER'" to="/prevision" class="mobile-link" @click="mobileMenuOpen = false">
          Module Prévision
        </router-link>
        
        <!-- Affiche "Connexion" si pas connecté -->
        <router-link v-if="!isUserLoggedIn" to="/login" class="mobile-link" @click="mobileMenuOpen = false">
          Connexion
        </router-link>
        
        <!-- Affiche "Déconnexion" si connecté -->
        <a v-if="isUserLoggedIn" href="#" class="mobile-link" @click.prevent="handleLogout">
          Déconnexion
        </a>
      </div>
    </header>

    <main>
      <router-view />
    </main>
  </div>
</template>

<script>
import { store } from "@/store.js"

export default {
  name: 'App',
  data() {
    return {
      store: store,
      mobileMenuOpen: false
    }
  },
  watch: {
    $route() {
      this.mobileMenuOpen = false;
    }
  },
  computed: {
    isUserLoggedIn() {
      return this.store.isLoggedIn;
    },
    userRole() {
      return this.store.role;
    }
  },
  methods: {
    handleLogout() {
      this.store.logout();
      this.mobileMenuOpen = false;
      this.$router.push('/login');
    }
  }
}
</script>

<style scoped src="@/assets/navbar.css"></style>