<template>
  <div class="crypto-details-container">
    <!-- Barre de sélection des cryptos -->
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
            :ref="el => { if (selectedCrypto?.name === crypto.name) activeCryptoBtn = el }"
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
    <div class="main-content">
      <div v-if="loading" class="loading">
        <div class="spinner"></div>
      </div>

      <div v-else>
        <!-- En-tête avec prix et stats -->
        <div class="stats-header">
          <div class="price-section">
            <div class="crypto-title">
              <!-- Bouton Favori -->
              <button 
                @click="toggleFavori" 
                class="favori-btn"
                :class="{ 'is-favori': isFavori }"
                :title="isFavori ? 'Retirer des favoris' : 'Ajouter aux favoris'"
              >
                <svg v-if="isFavori" width="24" height="24" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="2">
                  <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
                </svg>
                <svg v-else width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
                </svg>
              </button>
              <span class="title-icon" :style="{ color: currentConfig.color }">
                {{ currentConfig.icon }}
              </span>
              <div>
                <h1>{{ selectedCrypto?.name }}</h1>
                <p class="subtitle">{{ selectedCrypto?.symbol }}</p>
              </div>
            </div>

            <div class="price-info">
              <span class="current-price">${{ formatPrice(currentPrice) }}</span>
              <span :class="['price-change', priceChange >= 0 ? 'positive' : 'negative']">
                <svg v-if="priceChange >= 0" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
                </svg>
                <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
                </svg>
                {{ Math.abs(priceChange).toFixed(2) }}%
              </span>
            </div>
          </div>

          <!-- Boutons de période -->
          <div class="time-range-selector">
            <button
              v-for="range in timeRanges"
              :key="range"
              @click="changeTimeWindow(range);"
              :class="['range-btn', { active: timeRange === range }]"
              :style="timeRange === range ? { background: currentConfig.color } : {}"
            >
              {{ range }}
            </button>
          </div>
        </div>

        <!-- Grid de stats -->
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-label">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="1" x2="12" y2="23"></line>
                <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>
              </svg>
              Volume 24h
            </div>
            <div class="stat-value">${{ formatLargeNumber(currentVolume) }}</div>
          </div>

          <div class="stat-card">
            <div class="stat-label">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>
              </svg>
              Stock circulant
            </div>
            <div class="stat-value">{{ formatLargeNumber(currentStock) }}</div>
          </div>

          <div class="stat-card">
            <div class="stat-label">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="20" x2="12" y2="10"></line>
                <line x1="18" y1="20" x2="18" y2="4"></line>
                <line x1="6" y1="20" x2="6" y2="16"></line>
              </svg>
              Variation
            </div>
            <div class="stat-value">{{ currentVariation.toFixed(2) }}%</div>
          </div>

          <div class="stat-card">
            <div class="stat-label">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"></circle>
                <polyline points="12 6 12 12 16 14"></polyline>
              </svg>
              Dernière MAJ
            </div>
            <div class="stat-value">{{ minutesSinceUpdate }} minutes</div>
          </div>
        </div>

        <!-- Graphiques -->
        <div class="charts-grid">
          <div class="chart-card">
            <h3>Évolution du prix</h3>
            <canvas ref="priceChart"></canvas>
          </div>

          <div class="chart-card">
            <h3>Volume d'échange</h3>
            <canvas ref="volumeChart"></canvas>
          </div>

          <div class="chart-card">
            <h3>Variation horaire</h3>
            <canvas ref="variationChart"></canvas>
          </div>

          <div class="chart-card">
            <h3>Stock circulant</h3>
            <canvas ref="stockChart"></canvas>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import Chart from 'chart.js/auto';
import {store} from '@/store.js'
import apiFetch from '@/WrapperAppelApi';

export default {
  name: 'CryptoDetails',
  data() {
    return {
      isFavori: false,
      store: store,
      CRYPTO_CONFIG: {
        'BTC':  { color: 'hsl(33, 93%, 54%)',  icon: '₿' },
        'ETH':  { color: 'hsl(227, 75%, 65%)', icon: 'Ξ' },
        'ADA':  { color: 'hsl(222, 100%, 34%)', icon: '₳' },
        'SOL':  { color: 'hsl(168, 100%, 42%)', icon: '◎' },
        'DOT':  { color: 'hsl(328, 100%, 45%)', icon: '●' },
        'XRP':  { color: 'hsl(139, 100%, 17%)', icon: 'X' },
        'USDT': { color: 'hsl(162, 62%, 39%)',  icon: '₮' },
        'BNB':  { color: 'hsl(43, 90%, 57%)',  icon: 'B' }
      },
      cryptoList: [],
      selectedCrypto: null,
      cryptoData: [],
      loading: true,
      timeRange: '24h',
      timeRanges: ['1h', '24h', '7j', '30j', '1an'],
      charts: {},
      scrollPosition: 0,
      maxScroll: 0,
      activeCryptoBtn: null,
      searchQuery: ''
    };
  },
  computed: {
    filteredCryptoList() {
      if (!this.searchQuery) return this.cryptoList;
      
      const query = this.searchQuery.toLowerCase();
      return this.cryptoList.filter(crypto => 
        crypto.name.toLowerCase().includes(query) || 
        crypto.symbol.toLowerCase().includes(query)
      );
    },
    currentConfig() {
      return this.selectedCrypto ? this.getCryptoConfig(this.selectedCrypto.symbol) : { color: '#3b82f6', icon: '?' };
    },
    currentPrice() {
      return this.cryptoData[0]?.prixUSD || 0;
    },
    currentVolume() {
      return this.cryptoData[0]?.volumeEchange || 0;
    },
    currentStock() {
      return this.cryptoData[0]?.stock || 0;
    },
    currentVariation() {
      return this.cryptoData[0]?.variation || 0;
    },
    priceChange() {
      if (this.cryptoData.length < 2) return 0;
      const last = this.cryptoData[0].prixUSD;
      const first = this.cryptoData[this.cryptoData.length - 1].prixUSD;
      return ((last - first) / first) * 100;
    },
    minutesSinceUpdate() {
      if (!this.cryptoData || this.cryptoData.length === 0) return 0;
      const lastData = this.cryptoData[0];
      const updateTime = new Date(lastData.timestamp);
      const now = new Date();
      const diffInMs = now - updateTime;
      const diffInMinutes = Math.floor(diffInMs / (1000 * 60));
      return diffInMinutes > 0 ? diffInMinutes : 0;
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
        // Convertir la couleur HSL en format avec alpha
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

    formatPrice(value) {
      return value.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    },

    formatLargeNumber(value) {
      if (value >= 1e9) return (value / 1e9).toFixed(2) + 'B';
      if (value >= 1e6) return (value / 1e6).toFixed(2) + 'M';
      if (value >= 1e3) return (value / 1e3).toFixed(2) + 'K';
      return value.toFixed(2);
    },

    async selectCrypto(crypto) {
      this.selectedCrypto = crypto;
      await this.checkFavori();
      await this.changeTimeWindow(this.timeRange);
      
      this.$nextTick(() => {
        if (this.activeCryptoBtn) {
          this.activeCryptoBtn.scrollIntoView({
            behavior: 'smooth',
            block: 'nearest',
            inline: 'center'
          });
        }
      });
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
    async toggleFavori() {
      if (!this.selectedCrypto) return;
      
      try {
        const response = await apiFetch('https://localhost:32080/favoris/toggle', {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({ cryptoName: this.selectedCrypto.name })
        });
        
        if (response.ok) {
          const data = await response.json();
          this.isFavori = data.isFavori;
        }
      } catch (error) {
        console.error('Erreur toggle favori:', error);
      }
    },

    async checkFavori() {
      if (!this.selectedCrypto) {
        this.isFavori = false;
        return;
      }
      
      try {
        const response = await apiFetch(`https://localhost:32080/favoris/check/${this.selectedCrypto.name}`, {
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });
        
        if (response.ok) {
          const data = await response.json();
          this.isFavori = data.isFavori;
        }
      } catch (error) {
        console.error('Erreur check favori:', error);
        this.isFavori = false;
      }
    },
    async loadCryptoList() {
      try {
        const response = await apiFetch('https://localhost:32080/getAllCryptoNamesAndSymbol', {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${store.token}`, 
                'Content-Type': 'application/json'
            }
        });
        
        if (response.ok) {
          const names = await response.json();
          this.cryptoList = names.map(info => ({symbol: info[1], name: info[0], info}));
          if (this.cryptoList.length > 0) {
            this.selectedCrypto = this.cryptoList[0];
            await this.checkFavori();
            this.$forceUpdate();
            await this.changeTimeWindow(this.timeRange);
          }
        }
      } catch (error) {
        console.error('Erreur chargement cryptos:', error);
      }
    },

    async loadCryptoData(date) {
      this.loading = true;
      if(date){
        var link='https://localhost:32080/getInfoCrypto/'+this.selectedCrypto.name+"?dateTimestamp="+date
      }
      else{
        var link='https://localhost:32080/getInfoCrypto/'+this.selectedCrypto.name
      }
      try {
        const response = await apiFetch(link, {
          method: 'GET'
        });
        
        if (response.ok) {
          const data = await response.json();
          this.cryptoData = data || [];
          this.updateCharts();
        }
      } catch (error) {
        console.error('Erreur chargement données:', error);
      } finally {
        this.loading = false;
      }
    },

    updateCharts() {
      setTimeout(() => {
        this.createPriceChart();
        this.createVolumeChart();
        this.createVariationChart();
        this.createStockChart();
      }, 100);
    },

    createPriceChart() {
      const ctx = this.$refs.priceChart;
      if (!ctx || !this.cryptoData.length) return;

      if (this.charts.price) this.charts.price.destroy();

      const gradient = ctx.getContext('2d').createLinearGradient(0, 0, 0, 300);
      gradient.addColorStop(0, this.applyAlpha(this.currentConfig.color,'66'));
      gradient.addColorStop(1,  this.applyAlpha(this.currentConfig.color,'0'));

      this.charts.price = new Chart(ctx, {
        type: 'line',
        data: {
          labels: this.cryptoData.slice().reverse().map(d => new Date(d.timestamp).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' })),
          datasets: [{
            label: 'Prix (USD)',
            data: this.cryptoData.slice().reverse().map(d => d.prixUSD),
            borderColor: this.currentConfig.color,
            backgroundColor: gradient,
            fill: true,
            tension: 0.4,
            borderWidth: 2
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { display: false }
          },
          scales: {
            y: {
              ticks: { color: '#94a3b8' },
              grid: { color: 'rgba(71, 85, 105, 0.3)' }
            },
            x: {
              ticks: { color: '#94a3b8', maxRotation: 45, minRotation: 0 },
              grid: { color: 'rgba(71, 85, 105, 0.3)' }
            }
          }
        }
      });
    },

    createVolumeChart() {
      const ctx = this.$refs.volumeChart;
      if (!ctx || !this.cryptoData.length) return;

      if (this.charts.volume) this.charts.volume.destroy();

      this.charts.volume = new Chart(ctx, {
        type: 'bar',
        data: {
          labels: this.cryptoData.slice().reverse().map(d => new Date(d.timestamp).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' })),
          datasets: [{
            label: 'Volume',
            data: this.cryptoData.slice().reverse().map(d => d.volumeEchange),
            backgroundColor: this.currentConfig.color,
            borderRadius: 4
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { display: false } },
          scales: {
            y: {
              ticks: { color: '#94a3b8' },
              grid: { color: 'rgba(71, 85, 105, 0.3)' }
            },
            x: {
              ticks: { color: '#94a3b8', maxRotation: 45, minRotation: 0 },
              grid: { color: 'rgba(71, 85, 105, 0.3)' }
            }
          }
        }
      });
    },

    createVariationChart() {
      const ctx = this.$refs.variationChart;
      if (!ctx || !this.cryptoData.length) return;

      if (this.charts.variation) this.charts.variation.destroy();

      this.charts.variation = new Chart(ctx, {
        type: 'line',
        data: {
          labels: this.cryptoData.slice().reverse().map(d => new Date(d.timestamp).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' })),
          datasets: [{
            label: 'Variation (%)',
            data: this.cryptoData.slice().reverse().map(d => d.variation),
            borderColor: this.currentConfig.color,
            pointBackgroundColor: this.currentConfig.color,
            pointBorderColor: '#fff',
            pointBorderWidth: 2,
            pointRadius: 3,
            fill: false,
            tension: 0.4,
            borderWidth: 2
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { display: false } },
          scales: {
            y: {
              ticks: { color: '#94a3b8' },
              grid: { color: 'rgba(71, 85, 105, 0.3)' }
            },
            x: {
              ticks: { color: '#94a3b8', maxRotation: 45, minRotation: 0 },
              grid: { color: 'rgba(71, 85, 105, 0.3)' }
            }
          }
        }
      });
    },

    createStockChart() {
      const ctx = this.$refs.stockChart;
      if (!ctx || !this.cryptoData.length) return;

      if (this.charts.stock) this.charts.stock.destroy();

      const gradient = ctx.getContext('2d').createLinearGradient(0, 0, 0, 300);
      gradient.addColorStop(0, this.applyAlpha(this.currentConfig.color,"60"));
      gradient.addColorStop(1, this.applyAlpha(this.currentConfig.color,"0"));

      this.charts.stock = new Chart(ctx, {
        type: 'line',
        data: {
          labels: this.cryptoData.slice().reverse().map(d => new Date(d.timestamp).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' })),
          datasets: [{
            label: 'Stock',
            data: this.cryptoData.slice().reverse().map(d => d.stock),
            borderColor: this.currentConfig.color,
            backgroundColor: gradient,
            fill: true,
            tension: 0.4,
            borderWidth: 2
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { display: false } },
          scales: {
            y: {
              ticks: { color: '#94a3b8' },
              grid: { color: 'rgba(71, 85, 105, 0.3)' }
            },
            x: {
              ticks: { color: '#94a3b8', maxRotation: 45, minRotation: 0 },
              grid: { color: 'rgba(71, 85, 105, 0.3)' }
            }
          }
        }
      });
    },

    applyAlpha(color, alpha) {
      if (color.startsWith('hsl')) {
        return color.replace('hsl', 'hsla').replace(')', `, ${alpha})`);
      }
      else{
        const hexAlpha = Math.round(alpha * 255).toString(16).padStart(2, '0');
      return `${color}${hexAlpha}`;
      }
    },

    async changeTimeWindow(range){
      this.timeRange = range;
      const now = Date.now();

      const ranges = {
        '1h': 60 * 60 * 1000,
        '24h': 24 * 60 * 60 * 1000,
        '7j': 7 * 24 * 60 * 60 * 1000,
        '30j': 30 * 24 * 60 * 60 * 1000,
        '1an': 365 * 24 * 60 * 60 * 1000
      };

      const timestampCible = now - ranges[range];

      await this.loadCryptoData(timestampCible);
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
     const resizeHandler = () => {
      Object.values(this.charts).forEach(chart => chart?.resize());
    };

    let timeout;
    this._debouncedResize = () => {
      clearTimeout(timeout);
      timeout = setTimeout(resizeHandler, 150);
    };

    window.addEventListener('resize', this._debouncedResize);
  },

  beforeUnmount() {
    Object.values(this.charts).forEach(chart => chart?.destroy());
    window.removeEventListener('resize', this._debouncedResize);
    const wrapper = this.$refs.cryptoListWrapper;
    if (wrapper) {
      wrapper.removeEventListener('scroll', this.updateScrollPosition);
    }
  }
};
</script>
<style scoped src="@/assets/detailCrypto.css"></style>