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

          <router-link v-if="userRole" to="/details" class="nav-link">
            Cryptos
          </router-link>

          <router-link v-if="userRole" to="/prevision" class="nav-link">
            Prévisions
          </router-link>

          <router-link v-if="userRole" to="/comparaison" class="nav-link">
            Comparaison
          </router-link>
          
          <!-- Affiche "Connexion" si pas connecté -->
          <router-link v-if="!isUserLoggedIn" to="/login" class="nav-link">
            Connexion
          </router-link>
          
          <!-- Menu utilisateur si connecté -->
          <div v-if="isUserLoggedIn" class="user-menu-container" ref="userMenuContainer">
            <button class="user-menu-btn" @click="toggleUserMenu">
              <div class="user-avatar">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                  <circle cx="12" cy="7" r="4"></circle>
                </svg>
              </div>
              <span class="user-label">Mon compte</span>
              <svg class="chevron" :class="{ 'rotated': userMenuOpen }" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="6 9 12 15 18 9"></polyline>
              </svg>
            </button>
            
            <!-- Dropdown menu -->
            <transition name="dropdown">
              <div v-if="userMenuOpen" class="user-dropdown">
                <div class="dropdown-header">
                  <div class="user-avatar large">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                      <circle cx="12" cy="7" r="4"></circle>
                    </svg>
                  </div>
                  <div class="user-info">
                    <span class="user-role">{{ this.store.username || 'Utilisateur' }}</span>
                  </div>
                </div>
                
                <div class="dropdown-divider"></div>
                
                <router-link to="/tableau-bord" class="dropdown-item" @click="userMenuOpen = false">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="3" width="7" height="7"></rect>
                    <rect x="14" y="3" width="7" height="7"></rect>
                    <rect x="14" y="14" width="7" height="7"></rect>
                    <rect x="3" y="14" width="7" height="7"></rect>
                  </svg>
                  Tableau de Bord
                </router-link>
                
                <router-link to="/portefeuille" class="dropdown-item" @click="userMenuOpen = false">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="2" y="4" width="20" height="16" rx="2"></rect>
                    <path d="M2 10h20"></path>
                  </svg>
                  Mon Portefeuille
                </router-link>
                
                <router-link to="/details" class="dropdown-item" @click="userMenuOpen = false">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="18" y1="20" x2="18" y2="10"></line>
                    <line x1="12" y1="20" x2="12" y2="4"></line>
                    <line x1="6" y1="20" x2="6" y2="14"></line>
                  </svg>
                  Voir les cryptos
                </router-link>

                <router-link to="/comparaison" class="dropdown-item" @click="userMenuOpen = false">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="18" y1="20" x2="18" y2="10"></line>
                    <line x1="12" y1="20" x2="12" y2="4"></line>
                    <line x1="6" y1="20" x2="6" y2="14"></line>
                  </svg>
                  Comparer les cryptos
                </router-link>
                
                <div class="dropdown-divider"></div>
                
                <button class="dropdown-item logout" @click="handleLogout">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                    <polyline points="16 17 21 12 16 7"></polyline>
                    <line x1="21" y1="12" x2="9" y2="12"></line>
                  </svg>
                  Déconnexion
                </button>
              </div>
            </transition>
          </div>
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
        <router-link to="/" class="mobile-link" @click="mobileMenuOpen = false">Accueil</router-link>
        <router-link v-if="userRole" to="/details" class="mobile-link" @click="mobileMenuOpen = false">Cryptos</router-link>
        <router-link v-if="userRole" to="/prevision" class="mobile-link" @click="mobileMenuOpen = false">Prévisions</router-link>
        <router-link v-if="userRole" to="/comparaison" class="mobile-link" @click="mobileMenuOpen = false">Comparaison</router-link>
        
        <template v-if="isUserLoggedIn">
          <div class="mobile-divider"></div>
          <router-link to="/tableau-bord" class="mobile-link" @click="mobileMenuOpen = false">Tableau de Bord</router-link>
          <router-link to="/portefeuille" class="mobile-link" @click="mobileMenuOpen = false">Mon Portefeuille</router-link>
          <button class="mobile-link logout" @click="handleLogout">Déconnexion</button>
        </template>
        
        <router-link v-if="!isUserLoggedIn" to="/login" class="mobile-link" @click="mobileMenuOpen = false">Connexion</router-link>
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
      mobileMenuOpen: false,
      userMenuOpen: false
    }
  },
  watch: {
    $route() {
      this.mobileMenuOpen = false;
      this.userMenuOpen = false;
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
      this.userMenuOpen = false;
      this.$router.push('/login');
    },
    toggleUserMenu() {
      this.userMenuOpen = !this.userMenuOpen;
    },
    handleClickOutside(event) {
      const container = this.$refs.userMenuContainer;
      if (container && !container.contains(event.target)) {
        this.userMenuOpen = false;
      }
    }
  },
  mounted() {
    document.addEventListener('click', this.handleClickOutside);
  },
  beforeUnmount() {
    document.removeEventListener('click', this.handleClickOutside);
  }
}
</script>

<style scoped src="@/assets/navbar.css"></style>