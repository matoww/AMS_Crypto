<template>
  <div class="dashboard-page">
    <!-- Background animé -->
    <div class="background-effects">
      <div class="grid-overlay"></div>
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>
      <div class="glow glow-3"></div>
    </div>

    <!-- Header -->
    <header class="dashboard-header">
      <div class="header-content">
        <div class="title-section">
          <h1>
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="7" height="7"></rect>
              <rect x="14" y="3" width="7" height="7"></rect>
              <rect x="14" y="14" width="7" height="7"></rect>
              <rect x="3" y="14" width="7" height="7"></rect>
            </svg>
            Mon Tableau de Bord
          </h1>
          <p class="subtitle">Suivez vos cryptomonnaies favorites en temps réel</p>
        </div>

        <div class="header-stats">
          <div class="stat-badge">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
            </svg>
            {{ favoris.length }} favoris
          </div>
          <button @click="refreshAll" class="refresh-btn" :disabled="loading">
            <svg :class="{ 'spinning': loading }" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M23 4v6h-6"></path>
              <path d="M1 20v-6h6"></path>
              <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"></path>
            </svg>
            Actualiser
          </button>
        </div>
      </div>
    </header>

    <!-- Contenu principal -->
    <main class="dashboard-content">
      <!-- Message si pas de favoris -->
      <div v-if="!loading && favoris.length === 0" class="empty-state">
        <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
          <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
        </svg>
        <h2>Aucun favori</h2>
        <p>Ajoutez des cryptomonnaies à vos favoris depuis la page de détails pour les retrouver ici.</p>
        <router-link to="/details" class="cta-btn">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"></circle>
            <line x1="12" y1="8" x2="12" y2="16"></line>
            <line x1="8" y1="12" x2="16" y2="12"></line>
          </svg>
          Explorer les cryptos
        </router-link>
      </div>

      <!-- Tableau des favoris -->
      <div v-else class="favorites-table-container">
        <div class="table-header">
          <h2>
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
            </svg>
            Mes Cryptos Favorites
          </h2>
          <div class="last-update" v-if="lastUpdate">
            Dernière mise à jour: {{ formatTime(lastUpdate) }}
          </div>
        </div>

        <!-- Loading -->
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Chargement des données...</p>
        </div>

        <!-- Tableau -->
        <div v-else class="table-wrapper">
          <table class="favorites-table">
            <thead>
              <tr>
                <th class="th-crypto">Crypto</th>
                <th class="th-price">Prix</th>
                <th class="th-change">Variation 24h</th>
                <th class="th-volume">Volume 24h</th>
                <th class="th-stock">Stock circulant</th>
                <th class="th-marketcap">Market Cap</th>
                <th class="th-stability">Stabilité</th>
                <th class="th-actions">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in favoritesWithData" :key="item.crypto.idCrypto" class="crypto-row">
                <!-- Crypto -->
                <td class="td-crypto">
                  <div class="crypto-cell">
                    <span class="crypto-icon" :style="{ color: getCryptoColor(item.crypto.symbole) }">
                      {{ getCryptoIcon(item.crypto.symbole) }}
                    </span>
                    <div class="crypto-info">
                      <span class="crypto-name">{{ item.crypto.nom }}</span>
                      <span class="crypto-symbol">{{ item.crypto.symbole }}</span>
                    </div>
                  </div>
                </td>

                <!-- Prix -->
                <td class="td-price">
                  <span class="price-value">${{ formatPrice(item.data?.prixUSD || 0) }}</span>
                </td>

                <!-- Variation -->
                <td class="td-change">
                  <span :class="['change-badge', (item.data?.variation || 0) >= 0 ? 'positive' : 'negative']">
                    <svg v-if="(item.data?.variation || 0) >= 0" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
                    </svg>
                    <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
                    </svg>
                    {{ (item.data?.variation || 0) >= 0 ? '+' : '' }}{{ (item.data?.variation || 0).toFixed(2) }}%
                  </span>
                </td>

                <!-- Volume -->
                <td class="td-volume">
                  ${{ formatLargeNumber(item.data?.volumeEchange || 0) }}
                </td>

                <!-- Stock -->
                <td class="td-stock">
                  {{ formatLargeNumber(item.data?.stock || 0) }}
                </td>

                <!-- Market Cap -->
                <td class="td-marketcap">
                  ${{ formatLargeNumber((item.data?.prixUSD || 0) * (item.data?.stock || 0)) }}
                </td>

                <!-- Stabilité -->
                <td class="td-stability">
                  <div class="stability-indicator">
                    <div class="stability-bar">
                      <div 
                        class="stability-fill" 
                        :style="{ 
                          width: getStabilityPercent(item.data?.stable || 0) + '%',
                          background: getStabilityColor(item.data?.stable || 0)
                        }"
                      ></div>
                    </div>
                    <span class="stability-value">{{ (item.data?.stable || 0).toFixed(2) }}</span>
                  </div>
                </td>

                <!-- Actions -->
                <td class="td-actions">
                  <div class="action-buttons">
                    <router-link :to="`/details?crypto=${item.crypto.nom}`" class="action-btn view">
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                        <circle cx="12" cy="12" r="3"></circle>
                      </svg>
                    </router-link>
                    <router-link :to="`/comparaison?crypto1=${item.crypto.nom}`" class="action-btn compare">
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <line x1="18" y1="20" x2="18" y2="10"></line>
                        <line x1="12" y1="20" x2="12" y2="4"></line>
                        <line x1="6" y1="20" x2="6" y2="14"></line>
                      </svg>
                    </router-link>
                    <button @click="removeFavori(item.crypto.nom)" class="action-btn remove">
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <polyline points="3 6 5 6 21 6"></polyline>
                        <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      </svg>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Résumé rapide -->
      <div v-if="favoris.length > 0 && !loading" class="quick-summary">
        <div class="summary-card best-performer">
          <div class="summary-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
            </svg>
          </div>
          <div class="summary-content">
            <span class="summary-label">Meilleure performance</span>
            <span class="summary-value" :style="{ color: getCryptoColor(bestPerformer?.crypto?.symbole) }">
              {{ bestPerformer?.crypto?.nom || '-' }}
              <small v-if="bestPerformer?.data">{{ bestPerformer.data.variation >= 0 ? '+' : '' }}{{ bestPerformer.data.variation?.toFixed(2) }}%</small>
            </span>
          </div>
        </div>

        <div class="summary-card worst-performer">
          <div class="summary-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
            </svg>
          </div>
          <div class="summary-content">
            <span class="summary-label">Moins bonne performance</span>
            <span class="summary-value" :style="{ color: getCryptoColor(worstPerformer?.crypto?.symbole) }">
              {{ worstPerformer?.crypto?.nom || '-' }}
              <small v-if="worstPerformer?.data">{{ worstPerformer.data.variation >= 0 ? '+' : '' }}{{ worstPerformer.data.variation?.toFixed(2) }}%</small>
            </span>
          </div>
        </div>

        <div class="summary-card highest-volume">
          <div class="summary-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>
            </svg>
          </div>
          <div class="summary-content">
            <span class="summary-label">Plus grand volume</span>
            <span class="summary-value" :style="{ color: getCryptoColor(highestVolume?.crypto?.symbole) }">
              {{ highestVolume?.crypto?.nom || '-' }}
              <small v-if="highestVolume?.data">${{ formatLargeNumber(highestVolume.data.volumeEchange) }}</small>
            </span>
          </div>
        </div>

        <div class="summary-card most-stable">
          <div class="summary-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
            </svg>
          </div>
          <div class="summary-content">
            <span class="summary-label">Plus stable</span>
            <span class="summary-value" :style="{ color: getCryptoColor(mostStable?.crypto?.symbole) }">
              {{ mostStable?.crypto?.nom || '-' }}
            </span>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { store } from '@/store.js';

export default {
  name: 'TableauBordView',
  data() {
    return {
      store,
      favoris: [],
      cryptoDataMap: {},
      loading: true,
      lastUpdate: null,
      CRYPTO_CONFIG: {
        'BTC': { color: '#f7931a', icon: '₿' },
        'ETH': { color: '#627eea', icon: 'Ξ' },
        'ADA': { color: '#0033ad', icon: '₳' },
        'SOL': { color: '#00ffa3', icon: '◎' },
        'DOT': { color: '#e6007a', icon: '●' },
        'XRP': { color: '#23292f', icon: 'X' },
        'USDT': { color: '#26a17b', icon: '₮' },
        'USDC': { color: '#2775ca', icon: '$' },
        'BNB': { color: '#f3ba2f', icon: 'B' }
      }
    };
  },

  computed: {
    favoritesWithData() {
      return this.favoris.map(fav => ({
        crypto: fav.cryptoMonnaie,
        data: this.cryptoDataMap[fav.cryptoMonnaie.nom] || null,
        dateAjout: fav.dateAjout
      }));
    },

    bestPerformer() {
      if (!this.favoritesWithData.length) return null;
      return this.favoritesWithData.reduce((best, curr) => {
        if (!best || (curr.data?.variation || -Infinity) > (best.data?.variation || -Infinity)) {
          return curr;
        }
        return best;
      }, null);
    },

    worstPerformer() {
      if (!this.favoritesWithData.length) return null;
      return this.favoritesWithData.reduce((worst, curr) => {
        if (!worst || (curr.data?.variation || Infinity) < (worst.data?.variation || Infinity)) {
          return curr;
        }
        return worst;
      }, null);
    },

    highestVolume() {
      if (!this.favoritesWithData.length) return null;
      return this.favoritesWithData.reduce((highest, curr) => {
        if (!highest || (curr.data?.volumeEchange || 0) > (highest.data?.volumeEchange || 0)) {
          return curr;
        }
        return highest;
      }, null);
    },

    mostStable() {
      if (!this.favoritesWithData.length) return null;
      return this.favoritesWithData.reduce((stable, curr) => {
        if (!stable || (curr.data?.stable || Infinity) < (stable.data?.stable || Infinity)) {
          return curr;
        }
        return stable;
      }, null);
    }
  },

  methods: {
    getCryptoIcon(symbol) {
      return this.CRYPTO_CONFIG[symbol]?.icon || symbol?.charAt(0) || '?';
    },

    getCryptoColor(symbol) {
      return this.CRYPTO_CONFIG[symbol]?.color || '#6366f1';
    },

    formatPrice(value) {
      if (!value) return '0.00';
      if (value < 0.01) {
        return value.toLocaleString('en-US', { minimumFractionDigits: 6, maximumFractionDigits: 8 });
      }
      return value.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    },

    formatLargeNumber(value) {
      if (!value) return '0';
      if (value >= 1e12) return (value / 1e12).toFixed(2) + 'T';
      if (value >= 1e9) return (value / 1e9).toFixed(2) + 'B';
      if (value >= 1e6) return (value / 1e6).toFixed(2) + 'M';
      if (value >= 1e3) return (value / 1e3).toFixed(2) + 'K';
      return value.toFixed(2);
    },

    formatTime(date) {
      return new Intl.DateTimeFormat('fr-FR', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      }).format(new Date(date));
    },

    getStabilityPercent(stability) {
      // Inverser: plus bas = plus stable = meilleur score
      const maxStability = 10;
      return Math.max(0, Math.min(100, (1 - stability / maxStability) * 100));
    },

    getStabilityColor(stability) {
      if (stability < 2) return '#86efac';
      if (stability < 5) return '#fbbf24';
      return '#fca5a5';
    },

    async loadFavoris() {
      try {
        const response = await fetch('https://localhost:32080/favoris', {
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });
        if (response.ok) {
          this.favoris = await response.json();
        }
      } catch (error) {
        console.error('Erreur chargement favoris:', error);
      }
    },

    async loadCryptoData(cryptoName) {
      try {
        const response = await fetch(`https://localhost:32080/getInfoCrypto/${cryptoName}?limit=1`, {
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });
        if (response.ok) {
          const data = await response.json();
          if (data && data.length > 0) {
            this.cryptoDataMap[cryptoName] = data[0];
          }
        }
      } catch (error) {
        console.error(`Erreur chargement data ${cryptoName}:`, error);
      }
    },

    async loadAllData() {
      this.loading = true;
      try {
        await this.loadFavoris();
        
        // Charger les données pour chaque favori
        const promises = this.favoris.map(fav => 
          this.loadCryptoData(fav.cryptoMonnaie.nom)
        );
        await Promise.all(promises);
        
        this.lastUpdate = new Date();
      } catch (error) {
        console.error('Erreur chargement données:', error);
      } finally {
        this.loading = false;
      }
    },

    async removeFavori(cryptoName) {
      try {
        const response = await fetch('https://localhost:32080/favoris/remove', {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({ cryptoName })
        });
        if (response.ok) {
          this.favoris = this.favoris.filter(f => f.cryptoMonnaie.nom !== cryptoName);
          delete this.cryptoDataMap[cryptoName];
        }
      } catch (error) {
        console.error('Erreur suppression favori:', error);
      }
    },

    async refreshAll() {
      await this.loadAllData();
    }
  },

  async mounted() {
    if (!this.store.isLoggedIn) {
      this.$router.push('/login');
      return;
    }
    await this.loadAllData();
  }
};
</script>

<style scoped src="@/assets/tableauBord.css"></style>