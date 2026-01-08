<template>
  <div class="comparison-page">
    <!-- Background animé -->
    <div class="background-effects">
      <div class="grid-overlay"></div>
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>
    </div>

    <!-- Header -->
    <header class="comparison-header">
      <div class="header-content">
        <h1>
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="20" x2="18" y2="10"></line>
            <line x1="12" y1="20" x2="12" y2="4"></line>
            <line x1="6" y1="20" x2="6" y2="14"></line>
          </svg>
          Comparaison de Cryptomonnaies
        </h1>
        <p class="subtitle">Analysez et comparez les performances de deux cryptos</p>
      </div>
    </header>

    <!-- Sélecteurs de cryptos -->
    <div class="selectors-container">
      <div class="selector-card">
        <label>Première crypto</label>
        <div class="select-wrapper">
          <select v-model="crypto1Name" @change="loadCrypto1Data">
            <option value="" disabled>Sélectionner...</option>
            <option v-for="crypto in cryptoList" :key="crypto.name" :value="crypto.name">
              {{ getCryptoIcon(crypto.symbol) }} {{ crypto.name }} ({{ crypto.symbol }})
            </option>
          </select>
        </div>
      </div>

      <div class="vs-badge">VS</div>

      <div class="selector-card">
        <label>Deuxième crypto</label>
        <div class="select-wrapper">
          <select v-model="crypto2Name" @change="loadCrypto2Data">
            <option value="" disabled>Sélectionner...</option>
            <option v-for="crypto in cryptoList" :key="crypto.name" :value="crypto.name">
              {{ getCryptoIcon(crypto.symbol) }} {{ crypto.name }} ({{ crypto.symbol }})
            </option>
          </select>
        </div>
      </div>
    </div>

    <!-- Contenu de comparaison -->
    <main class="comparison-content" v-if="crypto1Data && crypto2Data">
      <!-- Cartes de prix -->
      <div class="price-comparison">
        <div class="price-card" :style="{ '--accent': getCryptoColor(crypto1Symbol) }">
          <div class="crypto-header">
            <span class="crypto-icon">{{ getCryptoIcon(crypto1Symbol) }}</span>
            <div class="crypto-info">
              <h2>{{ crypto1Name }}</h2>
              <span class="symbol">{{ crypto1Symbol }}</span>
            </div>
          </div>
          <div class="price-value">${{ formatPrice(crypto1Data.prixUSD) }}</div>
          <div class="price-change" :class="crypto1Change >= 0 ? 'positive' : 'negative'">
            <svg v-if="crypto1Change >= 0" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
            </svg>
            <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
            </svg>
            {{ crypto1Change >= 0 ? '+' : '' }}{{ crypto1Change.toFixed(2) }}%
          </div>
        </div>

        <div class="price-card" :style="{ '--accent': getCryptoColor(crypto2Symbol) }">
          <div class="crypto-header">
            <span class="crypto-icon">{{ getCryptoIcon(crypto2Symbol) }}</span>
            <div class="crypto-info">
              <h2>{{ crypto2Name }}</h2>
              <span class="symbol">{{ crypto2Symbol }}</span>
            </div>
          </div>
          <div class="price-value">${{ formatPrice(crypto2Data.prixUSD) }}</div>
          <div class="price-change" :class="crypto2Change >= 0 ? 'positive' : 'negative'">
            <svg v-if="crypto2Change >= 0" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
            </svg>
            <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
            </svg>
            {{ crypto2Change >= 0 ? '+' : '' }}{{ crypto2Change.toFixed(2) }}%
          </div>
        </div>
      </div>

      <!-- Tableau comparatif -->
      <div class="comparison-table-container">
        <h3>
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
            <line x1="3" y1="9" x2="21" y2="9"></line>
            <line x1="9" y1="21" x2="9" y2="9"></line>
          </svg>
          Comparaison détaillée
        </h3>
        
        <table class="comparison-table">
          <thead>
            <tr>
              <th>Métrique</th>
              <th :style="{ color: getCryptoColor(crypto1Symbol) }">{{ crypto1Name }}</th>
              <th :style="{ color: getCryptoColor(crypto2Symbol) }">{{ crypto2Name }}</th>
              <th>Différence</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td class="metric-name">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="12" y1="1" x2="12" y2="23"></line>
                  <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>
                </svg>
                Prix actuel
              </td>
              <td>${{ formatPrice(crypto1Data.prixUSD) }}</td>
              <td>${{ formatPrice(crypto2Data.prixUSD) }}</td>
              <td :class="getPriceDiffClass()">
                {{ getPriceDiffText() }}
              </td>
            </tr>
            <tr>
              <td class="metric-name">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>
                </svg>
                Volume 24h
              </td>
              <td>${{ formatLargeNumber(crypto1Data.volumeEchange) }}</td>
              <td>${{ formatLargeNumber(crypto2Data.volumeEchange) }}</td>
              <td :class="getVolumeDiffClass()">
                {{ getVolumeDiffText() }}
              </td>
            </tr>
            <tr>
              <td class="metric-name">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"></circle>
                  <line x1="12" y1="8" x2="12" y2="16"></line>
                  <line x1="8" y1="12" x2="16" y2="12"></line>
                </svg>
                Stock circulant
              </td>
              <td>{{ formatLargeNumber(crypto1Data.stock) }}</td>
              <td>{{ formatLargeNumber(crypto2Data.stock) }}</td>
              <td class="neutral">-</td>
            </tr>
            <tr>
              <td class="metric-name">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="12" y1="20" x2="12" y2="10"></line>
                  <line x1="18" y1="20" x2="18" y2="4"></line>
                  <line x1="6" y1="20" x2="6" y2="16"></line>
                </svg>
                Variation
              </td>
              <td :class="crypto1Data.variation >= 0 ? 'positive' : 'negative'">
                {{ crypto1Data.variation >= 0 ? '+' : '' }}{{ crypto1Data.variation.toFixed(2) }}%
              </td>
              <td :class="crypto2Data.variation >= 0 ? 'positive' : 'negative'">
                {{ crypto2Data.variation >= 0 ? '+' : '' }}{{ crypto2Data.variation.toFixed(2) }}%
              </td>
              <td :class="getVariationDiffClass()">
                {{ getVariationWinner() }}
              </td>
            </tr>
            <tr>
              <td class="metric-name">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2L2 7l10 5 10-5-10-5z"></path>
                  <path d="M2 17l10 5 10-5"></path>
                  <path d="M2 12l10 5 10-5"></path>
                </svg>
                Market Cap estimé
              </td>
              <td>${{ formatLargeNumber(crypto1Data.prixUSD * crypto1Data.stock) }}</td>
              <td>${{ formatLargeNumber(crypto2Data.prixUSD * crypto2Data.stock) }}</td>
              <td :class="getMarketCapDiffClass()">
                {{ getMarketCapDiffText() }}
              </td>
            </tr>
            <tr>
              <td class="metric-name">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                  <line x1="9" y1="9" x2="15" y2="15"></line>
                  <line x1="15" y1="9" x2="9" y2="15"></line>
                </svg>
                Stabilité
              </td>
              <td>{{ crypto1Data.stable.toFixed(2) }}</td>
              <td>{{ crypto2Data.stable.toFixed(2) }}</td>
              <td :class="getStabilityDiffClass()">
                {{ getStabilityWinner() }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Graphique comparatif -->
      <div class="chart-comparison">
        <h3>
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>
          </svg>
          Évolution des prix (24h)
        </h3>
        <div class="chart-container">
          <canvas ref="comparisonChart"></canvas>
        </div>
      </div>

      <!-- Verdict -->
      <div class="verdict-section">
        <h3>
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"></circle>
            <line x1="12" y1="16" x2="12" y2="12"></line>
            <line x1="12" y1="8" x2="12.01" y2="8"></line>
          </svg>
          Résumé
        </h3>
        <div class="verdict-cards">
          <div class="verdict-card">
            <span class="verdict-label">Plus haute valeur</span>
            <span class="verdict-value" :style="{ color: getHigherPriceColor() }">
              {{ getHigherPriceCrypto() }}
            </span>
          </div>
          <div class="verdict-card">
            <span class="verdict-label">Meilleure performance</span>
            <span class="verdict-value" :style="{ color: getBetterPerformanceColor() }">
              {{ getBetterPerformanceCrypto() }}
            </span>
          </div>
          <div class="verdict-card">
            <span class="verdict-label">Plus grand volume</span>
            <span class="verdict-value" :style="{ color: getHigherVolumeColor() }">
              {{ getHigherVolumeCrypto() }}
            </span>
          </div>
          <div class="verdict-card">
            <span class="verdict-label">Plus stable</span>
            <span class="verdict-value" :style="{ color: getMoreStableColor() }">
              {{ getMoreStableCrypto() }}
            </span>
          </div>
        </div>
      </div>
    </main>

    <!-- État vide -->
    <div v-else class="empty-state">
      <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
        <line x1="18" y1="20" x2="18" y2="10"></line>
        <line x1="12" y1="20" x2="12" y2="4"></line>
        <line x1="6" y1="20" x2="6" y2="14"></line>
      </svg>
      <h2>Sélectionnez deux cryptomonnaies</h2>
      <p>Choisissez deux cryptos ci-dessus pour les comparer</p>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-overlay">
      <div class="spinner"></div>
      <p>Chargement des données...</p>
    </div>
  </div>
</template>

<script>
import Chart from 'chart.js/auto';
import { store } from '@/store.js';
import apiFetch from '@/WrapperAppelApi';

export default {
  name: 'ComparaisonView',
  data() {
    return {
      store,
      cryptoList: [],
      crypto1Name: '',
      crypto2Name: '',
      crypto1Data: null,
      crypto2Data: null,
      crypto1History: [],
      crypto2History: [],
      crypto1Symbol: '',
      crypto2Symbol: '',
      loading: false,
      chart: null,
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
    crypto1Change() {
      if (this.crypto1History.length < 2) return 0;
      const last = this.crypto1History[0].prixUSD;
      const first = this.crypto1History[this.crypto1History.length - 1].prixUSD;
      return ((last - first) / first) * 100;
    },
    crypto2Change() {
      if (this.crypto2History.length < 2) return 0;
      const last = this.crypto2History[0].prixUSD;
      const first = this.crypto2History[this.crypto2History.length - 1].prixUSD;
      return ((last - first) / first) * 100;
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

    async loadCryptoList() {
      try {
        const response = await apiFetch('https://localhost:32080/getAllCryptoNamesAndSymbol', {
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });
        if (response.ok) {
          const data = await response.json();
          this.cryptoList = data.map(item => ({ name: item[0], symbol: item[1] }));
        }
      } catch (error) {
        console.error('Erreur chargement liste crypto:', error);
      }
    },

    async loadCrypto1Data() {
      if (!this.crypto1Name) return;
      this.loading = true;
      
      const crypto = this.cryptoList.find(c => c.name === this.crypto1Name);
      this.crypto1Symbol = crypto?.symbol || '';
      
      try {
        const response = await apiFetch(`https://localhost:32080/getInfoCrypto/${this.crypto1Name}?limit=24`, {
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });
        if (response.ok) {
          this.crypto1History = await response.json();
          this.crypto1Data = this.crypto1History[0] || null;
          // Attendre le prochain tick pour que le DOM soit prêt
          this.$nextTick(() => {
            this.updateChart();
          });
        }
      } catch (error) {
        console.error('Erreur chargement crypto 1:', error);
      } finally {
        this.loading = false;
      }
    },

    async loadCrypto2Data() {
      if (!this.crypto2Name) return;
      this.loading = true;
      
      const crypto = this.cryptoList.find(c => c.name === this.crypto2Name);
      this.crypto2Symbol = crypto?.symbol || '';
      
      try {
        const response = await apiFetch(`https://localhost:32080/getInfoCrypto/${this.crypto2Name}?limit=24`, {
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });
        if (response.ok) {
          this.crypto2History = await response.json();
          this.crypto2Data = this.crypto2History[0] || null;
          // Attendre le prochain tick pour que le DOM soit prêt
          this.$nextTick(() => {
            this.updateChart();
          });
        }
      } catch (error) {
        console.error('Erreur chargement crypto 2:', error);
      } finally {
        this.loading = false;
      }
    },

    updateChart() {
      // Vérifier qu'on a les deux historiques
      if (!this.crypto1History.length || !this.crypto2History.length) return;
      
      // Attendre que le canvas soit rendu (v-if sur comparison-content)
      const ctx = this.$refs.comparisonChart?.getContext('2d');
      if (!ctx) {
        // Si le canvas n'est pas encore disponible, réessayer après un court délai
        setTimeout(() => this.updateChart(), 100);
        return;
      }

      if (this.chart) {
        this.chart.destroy();
      }

      // Normaliser les données (pourcentage de variation depuis le début)
      const normalize = (data) => {
        const reversed = [...data].reverse();
        const first = reversed[0]?.prixUSD || 1;
        return reversed.map(d => ((d.prixUSD - first) / first) * 100);
      };

      const labels = [...this.crypto1History].reverse().map((d, i) => `H-${this.crypto1History.length - 1 - i}`);
      
      this.chart = new Chart(ctx, {
        type: 'line',
        data: {
          labels,
          datasets: [
            {
              label: this.crypto1Name,
              data: normalize(this.crypto1History),
              borderColor: this.getCryptoColor(this.crypto1Symbol),
              backgroundColor: this.getCryptoColor(this.crypto1Symbol) + '20',
              fill: true,
              tension: 0.4
            },
            {
              label: this.crypto2Name,
              data: normalize(this.crypto2History),
              borderColor: this.getCryptoColor(this.crypto2Symbol),
              backgroundColor: this.getCryptoColor(this.crypto2Symbol) + '20',
              fill: true,
              tension: 0.4
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              labels: { color: '#cbd5e1' }
            },
            tooltip: {
              callbacks: {
                label: (ctx) => `${ctx.dataset.label}: ${ctx.parsed.y.toFixed(2)}%`
              }
            }
          },
          scales: {
            x: {
              grid: { color: 'rgba(71, 85, 105, 0.3)' },
              ticks: { color: '#94a3b8' }
            },
            y: {
              grid: { color: 'rgba(71, 85, 105, 0.3)' },
              ticks: {
                color: '#94a3b8',
                callback: (value) => value.toFixed(1) + '%'
              }
            }
          }
        }
      });
    },

    // Méthodes de comparaison
    getPriceDiffClass() {
      return 'neutral';
    },
    getPriceDiffText() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      const ratio = this.crypto1Data.prixUSD / this.crypto2Data.prixUSD;
      return `1:${ratio.toFixed(4)}`;
    },
    getVolumeDiffClass() {
      if (!this.crypto1Data || !this.crypto2Data) return 'neutral';
      return this.crypto1Data.volumeEchange > this.crypto2Data.volumeEchange ? 'positive' : 'negative';
    },
    getVolumeDiffText() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      const diff = ((this.crypto1Data.volumeEchange - this.crypto2Data.volumeEchange) / this.crypto2Data.volumeEchange) * 100;
      return (diff >= 0 ? '+' : '') + diff.toFixed(1) + '%';
    },
    getVariationDiffClass() {
      if (!this.crypto1Data || !this.crypto2Data) return 'neutral';
      return this.crypto1Data.variation > this.crypto2Data.variation ? 'positive' : 'negative';
    },
    getVariationWinner() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      return this.crypto1Data.variation > this.crypto2Data.variation ? this.crypto1Name : this.crypto2Name;
    },
    getMarketCapDiffClass() {
      if (!this.crypto1Data || !this.crypto2Data) return 'neutral';
      const mc1 = this.crypto1Data.prixUSD * this.crypto1Data.stock;
      const mc2 = this.crypto2Data.prixUSD * this.crypto2Data.stock;
      return mc1 > mc2 ? 'positive' : 'negative';
    },
    getMarketCapDiffText() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      const mc1 = this.crypto1Data.prixUSD * this.crypto1Data.stock;
      const mc2 = this.crypto2Data.prixUSD * this.crypto2Data.stock;
      const diff = ((mc1 - mc2) / mc2) * 100;
      return (diff >= 0 ? '+' : '') + diff.toFixed(1) + '%';
    },
    getStabilityDiffClass() {
      if (!this.crypto1Data || !this.crypto2Data) return 'neutral';
      return this.crypto1Data.stable < this.crypto2Data.stable ? 'positive' : 'negative';
    },
    getStabilityWinner() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      return this.crypto1Data.stable < this.crypto2Data.stable ? this.crypto1Name : this.crypto2Name;
    },

    // Verdict
    getHigherPriceCrypto() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      return this.crypto1Data.prixUSD > this.crypto2Data.prixUSD ? this.crypto1Name : this.crypto2Name;
    },
    getHigherPriceColor() {
      if (!this.crypto1Data || !this.crypto2Data) return '#94a3b8';
      return this.crypto1Data.prixUSD > this.crypto2Data.prixUSD 
        ? this.getCryptoColor(this.crypto1Symbol) 
        : this.getCryptoColor(this.crypto2Symbol);
    },
    getBetterPerformanceCrypto() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      return this.crypto1Change > this.crypto2Change ? this.crypto1Name : this.crypto2Name;
    },
    getBetterPerformanceColor() {
      if (!this.crypto1Data || !this.crypto2Data) return '#94a3b8';
      return this.crypto1Change > this.crypto2Change 
        ? this.getCryptoColor(this.crypto1Symbol) 
        : this.getCryptoColor(this.crypto2Symbol);
    },
    getHigherVolumeCrypto() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      return this.crypto1Data.volumeEchange > this.crypto2Data.volumeEchange ? this.crypto1Name : this.crypto2Name;
    },
    getHigherVolumeColor() {
      if (!this.crypto1Data || !this.crypto2Data) return '#94a3b8';
      return this.crypto1Data.volumeEchange > this.crypto2Data.volumeEchange 
        ? this.getCryptoColor(this.crypto1Symbol) 
        : this.getCryptoColor(this.crypto2Symbol);
    },
    getMoreStableCrypto() {
      if (!this.crypto1Data || !this.crypto2Data) return '-';
      return this.crypto1Data.stable < this.crypto2Data.stable ? this.crypto1Name : this.crypto2Name;
    },
    getMoreStableColor() {
      if (!this.crypto1Data || !this.crypto2Data) return '#94a3b8';
      return this.crypto1Data.stable < this.crypto2Data.stable 
        ? this.getCryptoColor(this.crypto1Symbol) 
        : this.getCryptoColor(this.crypto2Symbol);
    }
  },

  async mounted() {
    if (!this.store.isLoggedIn) {
      this.$router.push('/login');
      return;
    }
    await this.loadCryptoList();
  },

  beforeUnmount() {
    if (this.chart) {
      this.chart.destroy();
    }
  }
};
</script>

<style scoped src="@/assets/comparaison.css"></style>