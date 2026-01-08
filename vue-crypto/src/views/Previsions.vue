<template>
  <div class="prediction-page">
    <!-- Header avec navigation -->
    <div class="page-header">
      <div class="header-title">
        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
        </svg>
        <h1>Module de Prévision</h1>
      </div>
      <p class="header-subtitle">Analyse prédictive basée sur les moyennes mobiles et la régression linéaire</p>
    </div>

    <!-- Sélecteur de crypto (même style que DetailCrypto) -->
    <div class="crypto-selector">
      <div class="crypto-selector-inner">
        <!-- Barre de recherche -->
        <div class="search-container">
          <svg class="search-icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"></circle>
            <path d="m21 21-4.35-4.35"></path>
          </svg>
          <input 
            type="text" 
            v-model="searchQuery" 
            placeholder="Rechercher une crypto..."
            class="search-input"
          />
          <button 
            v-if="searchQuery" 
            @click="searchQuery = ''"
            class="clear-search"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>

        <!-- Navigation gauche -->
        <button 
          class="nav-arrow left" 
          @click="scrollLeft"
          :disabled="scrollPosition <= 0"
        >
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="15 18 9 12 15 6"></polyline>
          </svg>
        </button>
        
        <!-- Liste des cryptos -->
        <div class="crypto-list-wrapper" ref="cryptoListWrapper">
          <button
            v-for="crypto in filteredCryptoList"
            :key="crypto.name"
            @click="selectCrypto(crypto)"
            :class="['crypto-btn', { active: selectedCrypto?.name === crypto.name }]"
            :style="getCryptoButtonStyle(crypto)"
          >
            <span class="crypto-icon" :style="{ color: getCryptoConfig(crypto.symbol).color }">
              {{ getCryptoConfig(crypto.symbol).icon }}
            </span>
            <div class="crypto-info">
              <div class="crypto-name">{{ crypto.name }}</div>
              <div class="crypto-symbol">{{ crypto.symbol }}</div>
            </div>
          </button>
        </div>
        
        <!-- Navigation droite -->
        <button 
          class="nav-arrow right" 
          @click="scrollRight"
          :disabled="scrollPosition >= maxScroll"
        >
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="9 18 15 12 9 6"></polyline>
          </svg>
        </button>
      </div>
    </div>

    <!-- Contenu principal -->
    <div class="prediction-content">
      <!-- Loading -->
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>Calcul des prévisions...</p>
      </div>

      <template v-else-if="predictionData">
        <!-- Contrôles -->
        <div class="controls-panel">
          <div class="control-item">
            <label>
              <span class="control-label">Période SMA</span>
              <span class="control-value">{{ smaPeriod }}</span>
            </label>
            <input type="range" v-model="smaPeriod" min="3" max="50" @change="fetchPredictions" />
          </div>
          <div class="control-item">
            <label>
              <span class="control-label">Période EMA</span>
              <span class="control-value">{{ emaPeriod }}</span>
            </label>
            <input type="range" v-model="emaPeriod" min="3" max="50" @change="fetchPredictions" />
          </div>
          <div class="control-item">
            <label>
              <span class="control-label">Horizon</span>
              <span class="control-value">{{ predictionHorizon }}h</span>
            </label>
            <input type="range" v-model="predictionHorizon" min="1" max="24" @change="fetchPredictions" />
          </div>
          <div class="control-item">
            <label>
              <span class="control-label">Période</span>
            </label>
            <select v-model="timeRange" @change="fetchPredictions">
              <option value="1h">1 heure</option>
              <option value="24h">24 heures</option>
              <option value="7j">7 jours</option>
              <option value="30j">30 jours</option>
            </select>
          </div>
        </div>

        <!-- Graphique principal -->
        <div class="main-chart-card">
          <div class="chart-title">
            <h2>Prévision des prix - {{ selectedCrypto?.name }}</h2>
            <div class="chart-legend">
              <span class="legend-item"><span class="dot price"></span>Prix réel</span>
              <span class="legend-item"><span class="dot sma"></span>SMA</span>
              <span class="legend-item"><span class="dot ema"></span>EMA</span>
              <span class="legend-item"><span class="dot regression"></span>Régression</span>
              <span class="legend-item"><span class="dot prediction"></span>Prévision</span>
            </div>
          </div>
          <canvas ref="mainChart"></canvas>
        </div>

        <!-- Cartes de résumé -->
        <div class="summary-grid">
          <div class="summary-card sma">
            <div class="card-header">
              <span class="card-icon">📊</span>
              <span class="card-title">SMA ({{ smaPeriod }})</span>
            </div>
            <div class="card-value">${{ formatPrice(predictionData.currentSma) }}</div>
            <div :class="['card-signal', predictionData.smaSignal]">
              {{ getSignalLabel(predictionData.smaSignal) }}
            </div>
          </div>

          <div class="summary-card ema">
            <div class="card-header">
              <span class="card-icon">📈</span>
              <span class="card-title">EMA ({{ emaPeriod }})</span>
            </div>
            <div class="card-value">${{ formatPrice(predictionData.currentEma) }}</div>
            <div :class="['card-signal', predictionData.emaSignal]">
              {{ getSignalLabel(predictionData.emaSignal) }}
            </div>
          </div>

          <div class="summary-card regression">
            <div class="card-header">
              <span class="card-icon">📉</span>
              <span class="card-title">Régression</span>
            </div>
            <div class="card-value">${{ formatPrice(predictionData.regressionPrediction) }}</div>
            <div class="card-info">
              R² : {{ formatRSquared(predictionData.rSquared) }}%
            </div>
          </div>

          <div class="summary-card forecast">
            <div class="card-header">
              <span class="card-icon">🔮</span>
              <span class="card-title">Prévision {{ predictionHorizon }}h</span>
            </div>
            <div class="card-value">${{ formatPrice(predictionData.combinedPrediction) }}</div>
            <div :class="['card-change', predictionData.combinedChange >= 0 ? 'positive' : 'negative']">
              {{ predictionData.combinedChange >= 0 ? '+' : '' }}{{ predictionData.combinedChange.toFixed(2) }}%
            </div>
          </div>
        </div>

        <!-- Indicateurs techniques -->
        <div class="indicators-panel">
          <h3>Indicateurs Techniques</h3>
          <div class="indicators-row">
            <div class="indicator-item">
              <div class="indicator-header">
                <span>RSI (14)</span>
                <span :style="{ color: getRsiColor(predictionData.rsiValue) }">
                  {{ predictionData.rsiValue.toFixed(1) }}
                </span>
              </div>
              <div class="indicator-bar">
                <div 
                  class="indicator-fill" 
                  :style="{ 
                    width: predictionData.rsiValue + '%',
                    background: getRsiColor(predictionData.rsiValue)
                  }"
                ></div>
                <div class="rsi-zones">
                  <span class="zone oversold">Survendu</span>
                  <span class="zone neutral">Neutre</span>
                  <span class="zone overbought">Suracheté</span>
                </div>
              </div>
            </div>

            <div class="indicator-item">
              <div class="indicator-header">
                <span>Volatilité</span>
                <span>{{ predictionData.volatility.toFixed(2) }}%</span>
              </div>
              <div class="indicator-bar">
                <div 
                  class="indicator-fill volatility" 
                  :style="{ width: Math.min(predictionData.volatility * 10, 100) + '%' }"
                ></div>
              </div>
            </div>

            <div class="indicator-item">
              <div class="indicator-header">
                <span>Momentum</span>
                <span :class="predictionData.momentum >= 0 ? 'positive' : 'negative'">
                  {{ predictionData.momentum >= 0 ? '+' : '' }}{{ predictionData.momentum.toFixed(2) }}%
                </span>
              </div>
              <div class="indicator-bar momentum">
                <div class="momentum-center"></div>
                <div 
                  class="indicator-fill" 
                  :style="getMomentumStyle(predictionData.momentum)"
                ></div>
              </div>
            </div>

            <div class="indicator-item">
              <div class="indicator-header">
                <span>Fiabilité (R²)</span>
                <span>{{ formatRSquared(predictionData.rSquared) }}%</span>
              </div>
              <div class="indicator-bar">
                <div 
                  class="indicator-fill reliability" 
                  :style="{ width: getSafeRSquared(predictionData.rSquared) * 100 + '%' }"
                ></div>
              </div>
            </div>
          </div>
        </div>

        <!-- Disclaimer -->
        <div class="disclaimer">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"></circle>
            <line x1="12" y1="8" x2="12" y2="12"></line>
            <line x1="12" y1="16" x2="12.01" y2="16"></line>
          </svg>
          <p>
            Ces prévisions sont basées sur des modèles mathématiques simples (moyennes mobiles, régression linéaire) 
            et ne constituent pas des conseils financiers. Les performances passées ne préjugent pas des performances futures.
          </p>
        </div>
      </template>

      <!-- Aucune donnée -->
      <div v-else class="no-data">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <circle cx="12" cy="12" r="10"></circle>
          <line x1="12" y1="8" x2="12" y2="12"></line>
          <line x1="12" y1="16" x2="12.01" y2="16"></line>
        </svg>
        <p>Sélectionnez une cryptomonnaie pour voir les prévisions</p>
      </div>
    </div>
  </div>
</template>

<script>
import Chart from 'chart.js/auto';
import { store } from '@/store.js';
import apiFetch from '@/WrapperAppelApi';

export default {
  name: 'PredictionView',
  data() {
    return {
      store,
      cryptoList: [],
      selectedCrypto: null,
      predictionData: null,
      historicalData: [],
      loading: false,
      searchQuery: '',
      smaPeriod: 14,
      emaPeriod: 12,
      predictionHorizon: 6,
      timeRange: '24h',
      chart: null,
      scrollPosition: 0,
      maxScroll: 0,
      CRYPTO_CONFIG: {
        'BTC':  { color: 'hsl(33, 93%, 54%)',  icon: '₿' },
        'ETH':  { color: 'hsl(227, 75%, 65%)', icon: 'Ξ' },
        'ADA':  { color: 'hsl(222, 100%, 34%)', icon: '₳' },
        'SOL':  { color: 'hsl(168, 100%, 42%)', icon: '◎' },
        'DOT':  { color: 'hsl(328, 100%, 45%)', icon: '●' },
        'XRP':  { color: 'hsl(139, 100%, 17%)', icon: 'X' },
        'USDT': { color: 'hsl(162, 62%, 39%)',  icon: '₮' },
        'BNB':  { color: 'hsl(43, 90%, 57%)',  icon: 'B' }
      }
    };
  },
  computed: {
    filteredCryptoList() {
      if (!this.searchQuery) return this.cryptoList;
      const q = this.searchQuery.toLowerCase();
      return this.cryptoList.filter(c => 
        c.name.toLowerCase().includes(q) || c.symbol.toLowerCase().includes(q)
      );
    }
  },
  methods: {
    getCryptoConfig(symbol) {
      return this.CRYPTO_CONFIG[symbol] || {
        color: this.stringToColor(symbol),
        icon: symbol?.charAt(0) || '?'
      };
    },

    stringToColor(str) {
      let hash = 0;
      for (let i = 0; i < str.length; i++) {
        hash = str.charCodeAt(i) + ((hash << 5) - hash);
      }
      const h = Math.abs(hash) % 360;
      return `hsl(${h}, 70%, 60%)`;
    },

    getCryptoButtonStyle(crypto) {
      const config = this.getCryptoConfig(crypto.symbol);
      const isActive = this.selectedCrypto?.name === crypto.name;
      
      if (isActive) {
        const colorWithAlpha = this.applyAlpha(config.color, '0.33');
        const colorWithAlpha2 = this.applyAlpha(config.color, '0.22');
        
        return {
          background: `linear-gradient(135deg, ${colorWithAlpha}, ${colorWithAlpha2})`,
          borderColor: config.color
        };
      }
      
      return {
        background: 'rgba(51, 65, 85, 0.5)',
        borderColor: 'transparent'
      };
    },

    scrollLeft() {
      const wrapper = this.$refs.cryptoListWrapper;
      if (wrapper) {
        wrapper.scrollBy({ left: -300, behavior: 'smooth' });
      }
    },

    scrollRight() {
      const wrapper = this.$refs.cryptoListWrapper;
      if (wrapper) {
        wrapper.scrollBy({ left: 300, behavior: 'smooth' });
      }
    },

    updateScrollPosition() {
      const wrapper = this.$refs.cryptoListWrapper;
      if (wrapper) {
        this.scrollPosition = wrapper.scrollLeft;
        this.maxScroll = wrapper.scrollWidth - wrapper.clientWidth;
      }
    },

    formatPrice(value) {
      if (!value) return '0.00';
      return value.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    },

    getSignalLabel(signal) {
      const labels = {
        'bullish': '↗ Haussier',
        'bearish': '↘ Baissier',
        'neutral': '→ Neutre'
      };
      return labels[signal] || signal;
    },

    getRsiColor(value) {
      if (value >= 70) return '#ef4444';
      if (value <= 30) return '#22c55e';
      return '#f59e0b';
    },

    formatRSquared(value) {
      if (value === null || value === undefined || isNaN(value)) return '0.0';
      return (value * 100).toFixed(1);
    },

    getSafeRSquared(value) {
      if (value === null || value === undefined || isNaN(value)) return 0;
      return Math.max(0, Math.min(1, value));
    },

    getMomentumStyle(momentum) {
      const absValue = Math.min(Math.abs(momentum) * 5, 50);
      if (momentum >= 0) {
        return {
          width: absValue + '%',
          marginLeft: '50%',
          background: 'linear-gradient(90deg, #22c55e, #4ade80)'
        };
      }
      return {
        width: absValue + '%',
        marginLeft: (50 - absValue) + '%',
        background: 'linear-gradient(90deg, #f87171, #ef4444)'
      };
    },

    async loadCryptoList() {
      try {
        const response = await apiFetch('https://localhost:32080/getAllCryptoNamesAndSymbol', {
          headers: { 'Authorization': `Bearer ${store.token}` }
        });
        if (response.ok) {
          const data = await response.json();
          this.cryptoList = data.map(info => ({ name: info[0], symbol: info[1] }));
          if (this.cryptoList.length > 0) {
            this.selectCrypto(this.cryptoList[0]);
          }
        }
      } catch (error) {
        console.error('Erreur chargement cryptos:', error);
      }
    },

    async selectCrypto(crypto) {
      this.selectedCrypto = crypto;
      await this.fetchPredictions();
    },

    getTimestampForRange() {
      const now = Date.now();
      const ranges = {
        '1h': 60 * 60 * 1000,
        '24h': 24 * 60 * 60 * 1000,
        '7j': 7 * 24 * 60 * 60 * 1000,
        '30j': 30 * 24 * 60 * 60 * 1000
      };
      return now - (ranges[this.timeRange] || ranges['24h']);
    },

    async fetchPredictions() {
      if (!this.selectedCrypto) return;
      
      this.loading = true;
      
      try {
        const timestamp = this.getTimestampForRange();
        
        // S'assurer que les valeurs sont des entiers
        const smaPeriod = parseInt(this.smaPeriod);
        const emaPeriod = parseInt(this.emaPeriod);
        const horizon = parseInt(this.predictionHorizon);
        
        // Récupérer les données historiques
        const histResponse = await apiFetch(
          `https://localhost:32080/getInfoCrypto/${this.selectedCrypto.name}?dateTimestamp=${timestamp}`
        );
        if (histResponse.ok) {
          this.historicalData = await histResponse.json();
        } else {
          console.error('Erreur historique:', histResponse.status);
          this.historicalData = [];
        }

        // Récupérer les prévisions du backend
        const predResponse = await apiFetch(
          `https://localhost:32080/getPrediction/${this.selectedCrypto.name}?` +
          `smaPeriod=${smaPeriod}&emaPeriod=${emaPeriod}&` +
          `horizon=${horizon}&dateTimestamp=${timestamp}`,
          { headers: { 'Authorization': `Bearer ${store.token}` } }
        );
        
        if (predResponse.ok) {
          this.predictionData = await predResponse.json();
          
          // Attendre que le DOM soit mis à jour puis créer le graphique
          this.$nextTick(() => {
            setTimeout(() => {
              this.createChart();
            }, 100);
          });
        } else {
          console.error('Erreur prévision:', predResponse.status);
        }
      } catch (error) {
        console.error('Erreur prévisions:', error);
      } finally {
        this.loading = false;
      }
    },

    createChart() {
      const ctx = this.$refs.mainChart;
      
      // Vérifications de base
      if (!ctx) {
        console.error('Canvas non trouvé');
        return;
      }
      
      if (!this.historicalData || !Array.isArray(this.historicalData) || this.historicalData.length === 0) {
        console.error('Pas de données historiques:', this.historicalData);
        return;
      }
      
      if (!this.predictionData) {
        console.error('Pas de données de prévision');
        return;
      }

      // S'assurer que predictionHorizon est un entier
      const horizon = parseInt(this.predictionHorizon);

      if (this.chart) this.chart.destroy();

      // Les données historiques sont triées du plus récent au plus ancien, on inverse
      const prices = this.historicalData.slice().reverse().map(d => d.prixUSD);
      const labels = this.historicalData.slice().reverse().map(d =>
        new Date(d.timestamp).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' })
      );

      // Ajouter labels pour prévisions
      const lastTime = new Date(this.historicalData[0].timestamp);
      for (let i = 1; i <= horizon; i++) {
        const future = new Date(lastTime.getTime() + i * 60 * 60 * 1000);
        labels.push(future.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' }) + '*');
      }

      // Préparer les données SMA/EMA (peuvent être vides ou contenir des null)
      const smaData = this.predictionData.smaData && Array.isArray(this.predictionData.smaData) 
        ? [...this.predictionData.smaData, ...Array(horizon).fill(null)]
        : Array(prices.length + horizon).fill(null);
        
      const emaData = this.predictionData.emaData && Array.isArray(this.predictionData.emaData)
        ? [...this.predictionData.emaData, ...Array(horizon).fill(null)]
        : Array(prices.length + horizon).fill(null);
      
      // Ligne de régression étendue
      const regression = [];
      const slope = this.predictionData.regressionSlope || 0;
      const intercept = this.predictionData.regressionIntercept || prices[0] || 0;
      for (let i = 0; i < prices.length + horizon; i++) {
        regression.push(slope * i + intercept);
      }

      // Prévisions futures
      const predictedPrices = this.predictionData.predictedPrices && Array.isArray(this.predictionData.predictedPrices)
        ? this.predictionData.predictedPrices
        : [];
      const futurePrices = [...prices.map(() => null), ...predictedPrices];
      const extendedPrices = [...prices, ...Array(horizon).fill(null)];

      try {
        this.chart = new Chart(ctx, {
          type: 'line',
          data: {
            labels,
            datasets: [
              {
                label: 'Prix réel',
                data: extendedPrices,
                borderColor: this.getCryptoConfig(this.selectedCrypto.symbol).color,
                backgroundColor: this.applyAlpha(this.getCryptoConfig(this.selectedCrypto.symbol).color,'0.40'),
                fill: true,
                tension: 0.4,
                borderWidth: 2,
                pointRadius: 0
              },
              {
                label: 'SMA',
                data: smaData,
                borderColor: '#f59e0b',
                borderWidth: 2,
                borderDash: [5, 5],
                tension: 0.4,
                pointRadius: 0,
                fill: false
              },
              {
                label: 'EMA',
                data: emaData,
                borderColor: '#10b981',
                borderWidth: 2,
                tension: 0.4,
                pointRadius: 0,
                fill: false
              },
              {
                label: 'Régression',
                data: regression,
                borderColor: '#ec4899',
                borderWidth: 2,
                borderDash: [10, 5],
                tension: 0,
                pointRadius: 0,
                fill: false
              },
              {
                label: 'Prévision',
                data: futurePrices,
                borderColor: '#a855f7',
                backgroundColor: 'rgba(168, 85, 247, 0.2)',
                fill: true,
                tension: 0.4,
                borderWidth: 3,
                pointRadius: 4,
                pointBackgroundColor: '#a855f7'
              }
            ]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            interaction: { intersect: false, mode: 'index' },
            plugins: {
              legend: { display: false },
              tooltip: {
                backgroundColor: 'rgba(30, 41, 59, 0.95)',
                titleColor: '#fff',
                bodyColor: '#94a3b8',
                padding: 12
              }
            },
            scales: {
              y: {
                ticks: { color: '#94a3b8' },
                grid: { color: 'rgba(71, 85, 105, 0.3)' }
              },
              x: {
                ticks: { color: '#94a3b8', maxTicksLimit: 10 },
                grid: { color: 'rgba(71, 85, 105, 0.3)' }
              }
            }
          }
        });
      } catch (error) {
        console.error('Erreur création graphique:', error);
      }
    },
    applyAlpha(color, alpha) {
      if (color.startsWith('hsl')) {
        return color.replace('hsl', 'hsla').replace(')', `, ${alpha})`);
      }
      else{
        const hexAlpha = Math.round(alpha * 255).toString(16).padStart(2, '0');
      return `${color}${hexAlpha}`;
      }
    }
  },

  async mounted() {
    await this.loadCryptoList();
    this.$nextTick(() => {
      const wrapper = this.$refs.cryptoListWrapper;
      if (wrapper) {
        wrapper.addEventListener('scroll', this.updateScrollPosition);
        this.updateScrollPosition();
      }
    });
  },

  beforeUnmount() {
    if (this.chart) this.chart.destroy();
    const wrapper = this.$refs.cryptoListWrapper;
    if (wrapper) {
      wrapper.removeEventListener('scroll', this.updateScrollPosition);
    }
  }
};
</script>

<style scoped src="@/assets/prediction.css"></style>