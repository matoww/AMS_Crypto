<template>
  <div class="portfolio-page">
    <!-- Background animé -->
    <div class="background-effects">
      <div class="grid-overlay"></div>
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>
      <div class="glow glow-3"></div>
    </div>

    <!-- Header avec résumé du solde -->
    <header class="portfolio-header">
      <div class="header-content">
        <div class="portfolio-summary">
          <div class="balance-section">
            <span class="balance-label">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="2" y="4" width="20" height="16" rx="2"></rect>
                <path d="M2 10h20"></path>
              </svg>
              Solde disponible
            </span>
            <h1 class="balance-amount" :class="{ 'loading-shimmer': loadingPortefeuille }">
              {{ loadingPortefeuille ? '---' : formatCurrency(portefeuille?.solde || 0) }}
            </h1>
            <div class="balance-meta">
              <span class="portfolio-id" v-if="portefeuille?.idPortefeuille">
                ID: #{{ portefeuille.idPortefeuille }}
              </span>
            </div>
          </div>

          <div class="quick-stats">
            <div class="stat-item">
              <span class="stat-icon bullish">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
                </svg>
              </span>
              <div class="stat-content">
                <span class="stat-label">Valeur actifs</span>
                <span class="stat-value">{{ formatCurrency(totalAssetsValue) }}</span>
              </div>
            </div>
            <div class="stat-item">
              <span class="stat-icon" :class="totalProfitLoss >= 0 ? 'bullish' : 'bearish'">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline v-if="totalProfitLoss >= 0" points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
                  <polyline v-else points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
                </svg>
              </span>
              <div class="stat-content">
                <span class="stat-label">Profit/Perte</span>
                <span class="stat-value" :class="totalProfitLoss >= 0 ? 'positive' : 'negative'">
                  {{ totalProfitLoss >= 0 ? '+' : '' }}{{ formatCurrency(totalProfitLoss) }}
                </span>
              </div>
            </div>
            <div class="stat-item">
              <span class="stat-icon neutral">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"></circle>
                  <path d="M12 6v6l4 2"></path>
                </svg>
              </span>
              <div class="stat-content">
                <span class="stat-label">Transactions</span>
                <span class="stat-value">{{ transactions.length }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </header>

    <!-- Contenu principal -->
    <main class="portfolio-content">
      <!-- Onglets de navigation -->
      <div class="tabs-container">
        <div class="tabs">
          <button
            v-for="tab in tabs"
            :key="tab.id"
            @click="activeTab = tab.id"
            :class="['tab-btn', { active: activeTab === tab.id }]"
          >
            {{ tab.label }}
            <span v-if="tab.id === 'transactions' && transactions.length" class="tab-badge">
              {{ transactions.length }}
            </span>
          </button>
        </div>
      </div>

      <!-- Contenu des onglets -->
      <div class="tab-content">
        <!-- Onglet Actifs -->
        <section v-if="activeTab === 'actifs'" class="assets-section">
          <div class="section-header">
            <h2>
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"></circle>
                <path d="M12 6v12M6 12h12"></path>
              </svg>
              Mes Actifs
            </h2>
            <button @click="refreshActifs" class="refresh-btn" :disabled="loadingActifs">
              <svg :class="{ 'spinning': loadingActifs }" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M23 4v6h-6"></path>
                <path d="M1 20v-6h6"></path>
                <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"></path>
              </svg>
              Actualiser
            </button>
          </div>

          <div v-if="loadingActifs" class="loading-state">
            <div class="spinner"></div>
            <p>Chargement des actifs...</p>
          </div>

          <div v-else-if="actifs.length === 0" class="empty-state">
            <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
              <circle cx="12" cy="12" r="10"></circle>
              <path d="M12 8v4M12 16h.01"></path>
            </svg>
            <h3>Aucun actif</h3>
            <p>Commencez par acheter votre première cryptomonnaie</p>
            <button @click="activeTab = 'transaction'" class="cta-btn">
              Faire une transaction
            </button>
          </div>

          <div v-else class="assets-grid">
            <div
              v-for="actif in actifsWithDetails"
              :key="getActifKey(actif)"
              class="asset-card"
              :style="getAssetCardStyle(actif)"
            >
              <div class="asset-header">
                <div class="asset-icon" :style="{ background: getCryptoGradient(actif.cryptoMonnaie?.symbol) }">
                  {{ getCryptoIcon(actif.cryptoMonnaie?.symbol) }}
                </div>
                <div class="asset-info">
                  <h3>{{ actif.cryptoMonnaie?.nom || 'Crypto' }}</h3>
                  <span class="asset-symbol">{{ actif.cryptoMonnaie?.symbol || '???' }}</span>
                </div>
                <div class="asset-change" :class="actif.profitPercent >= 0 ? 'positive' : 'negative'">
                  {{ actif.profitPercent >= 0 ? '+' : '' }}{{ actif.profitPercent?.toFixed(2) || 0 }}%
                </div>
              </div>

              <div class="asset-details">
                <div class="detail-row">
                  <span class="detail-label">Quantité</span>
                  <span class="detail-value">{{ formatNumber(actif.quantite) }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Prix d'achat moyen</span>
                  <span class="detail-value">{{ formatCurrency(actif.prixAchatMoyen || 0) }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Prix actuel</span>
                  <span class="detail-value highlight">{{ formatCurrency(actif.currentPrice || 0) }}</span>
                </div>
                <div class="detail-row total">
                  <span class="detail-label">Valeur totale</span>
                  <span class="detail-value">{{ formatCurrency(actif.totalValue || 0) }}</span>
                </div>
              </div>

              <div class="asset-profit" :class="actif.profit >= 0 ? 'profit' : 'loss'">
                <span class="profit-label">{{ actif.profit >= 0 ? 'Profit' : 'Perte' }}</span>
                <span class="profit-value">
                  {{ actif.profit >= 0 ? '+' : '' }}{{ formatCurrency(actif.profit || 0) }}
                </span>
              </div>

              <div class="asset-actions">
                <button @click="prepareTransaction('ACHAT', actif.cryptoMonnaie)" class="action-btn buy">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="12" y1="5" x2="12" y2="19"></line>
                    <line x1="5" y1="12" x2="19" y2="12"></line>
                  </svg>
                  Acheter
                </button>
                <button @click="prepareTransaction('VENTE', actif.cryptoMonnaie)" class="action-btn sell">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="5" y1="12" x2="19" y2="12"></line>
                  </svg>
                  Vendre
                </button>
              </div>
            </div>
          </div>
        </section>

        <!-- Onglet Transaction -->
        <section v-if="activeTab === 'transaction'" class="transaction-section">
          <div class="transaction-card">
            <div class="transaction-header">
              <h2>
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>
                </svg>
                Nouvelle Transaction
              </h2>
            </div>

            <form @submit.prevent="executeTransaction" class="transaction-form">
              <!-- Type de transaction -->
              <div class="form-group">
                <label>Type de transaction</label>
                <div class="transaction-type-selector">
                  <button
                    type="button"
                    @click="transactionForm.typeTransaction = 'ACHAT'"
                    :class="['type-btn', { active: transactionForm.typeTransaction === 'ACHAT' }]"
                  >
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
                      <polyline points="17 6 23 6 23 12"></polyline>
                    </svg>
                    Acheter
                  </button>
                  <button
                    type="button"
                    @click="transactionForm.typeTransaction = 'VENTE'"
                    :class="['type-btn sell', { active: transactionForm.typeTransaction === 'VENTE' }]"
                  >
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
                      <polyline points="17 18 23 18 23 12"></polyline>
                    </svg>
                    Vendre
                  </button>
                </div>
              </div>

              <!-- Sélection crypto -->
              <div class="form-group">
                <label for="crypto-select">Cryptomonnaie</label>
                <div class="select-wrapper">
                  <select
                    id="crypto-select"
                    v-model="transactionForm.cryptoMonnaieName"
                    required
                    @change="updateSelectedCryptoPrice"
                  >
                    <option value="" disabled>Sélectionner une crypto</option>
                    <option v-for="crypto in cryptoList" :key="crypto.name" :value="crypto.name">
                      {{ getCryptoIcon(crypto.symbol) }} {{ crypto.name }} ({{ crypto.symbol }})
                    </option>
                  </select>
                  <svg class="select-icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="6 9 12 15 18 9"></polyline>
                  </svg>
                </div>
              </div>

              <!-- Prix actuel -->
              <div class="form-group price-display" v-if="selectedCryptoPrice">
                <label>Prix actuel</label>
                <div class="current-price-display">
                  <span class="price">{{ formatCurrency(selectedCryptoPrice) }}</span>
                  <span class="price-unit">par unité</span>
                </div>
              </div>

              <!-- Quantité -->
              <div class="form-group">
                <label for="quantity">Quantité</label>
                <div class="input-with-actions">
                  <input
                    type="number"
                    id="quantity"
                    v-model.number="transactionForm.nombre"
                    min="0.00000001"
                    step="any"
                    placeholder="0.00"
                    required
                  />
                  <div class="quick-amounts">
                    <button type="button" @click="setQuickAmount(0.25)">25%</button>
                    <button type="button" @click="setQuickAmount(0.5)">50%</button>
                    <button type="button" @click="setQuickAmount(0.75)">75%</button>
                    <button type="button" @click="setQuickAmount(1)">Max</button>
                  </div>
                </div>
              </div>

              <!-- Résumé de la transaction -->
              <div class="transaction-summary" v-if="transactionForm.nombre && selectedCryptoPrice">
                <div class="summary-row">
                  <span>Montant total</span>
                  <span class="summary-value">{{ formatCurrency(transactionTotal) }}</span>
                </div>
                <div class="summary-row" v-if="transactionForm.typeTransaction === 'ACHAT'">
                  <span>Solde après achat</span>
                  <span class="summary-value" :class="{ 'insufficient': (portefeuille?.solde || 0) - transactionTotal < 0 }">
                    {{ formatCurrency((portefeuille?.solde || 0) - transactionTotal) }}
                  </span>
                </div>
                <div class="summary-row" v-else>
                  <span>Solde après vente</span>
                  <span class="summary-value positive">
                    {{ formatCurrency((portefeuille?.solde || 0) + transactionTotal) }}
                  </span>
                </div>
              </div>

              <!-- Message d'erreur/succès -->
              <div v-if="transactionMessage" :class="['message', transactionSuccess ? 'success' : 'error']">
                {{ transactionMessage }}
              </div>

              <!-- Bouton de soumission -->
              <button
                type="submit"
                :class="['submit-btn', transactionForm.typeTransaction === 'VENTE' ? 'sell' : '']"
                :disabled="loadingTransaction || !canExecuteTransaction"
              >
                <span v-if="loadingTransaction" class="loading-state">
                  <span class="spinner-small"></span>
                  Traitement...
                </span>
                <span v-else>
                  {{ transactionForm.typeTransaction === 'ACHAT' ? 'Confirmer l\'achat' : 'Confirmer la vente' }}
                </span>
              </button>
            </form>
          </div>
        </section>

        <!-- Onglet Historique -->
        <section v-if="activeTab === 'transactions'" class="history-section">
          <div class="section-header">
            <h2>
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"></circle>
                <polyline points="12 6 12 12 16 14"></polyline>
              </svg>
              Historique des transactions
            </h2>
            <button @click="refreshTransactions" class="refresh-btn" :disabled="loadingTransactions">
              <svg :class="{ 'spinning': loadingTransactions }" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M23 4v6h-6"></path>
                <path d="M1 20v-6h6"></path>
                <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"></path>
              </svg>
              Actualiser
            </button>
          </div>

          <div v-if="loadingTransactions" class="loading-state">
            <div class="spinner"></div>
            <p>Chargement de l'historique...</p>
          </div>

          <div v-else-if="transactions.length === 0" class="empty-state">
            <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
              <polyline points="14 2 14 8 20 8"></polyline>
              <line x1="16" y1="13" x2="8" y2="13"></line>
              <line x1="16" y1="17" x2="8" y2="17"></line>
            </svg>
            <h3>Aucune transaction</h3>
            <p>Votre historique de transactions apparaîtra ici</p>
          </div>

          <div v-else class="transactions-list">
            <div
              v-for="transaction in sortedTransactions"
              :key="transaction.idTransaction"
              :class="['transaction-item', getTransactionTypeClass(transaction)]"
            >
              <div class="transaction-icon" :class="getTransactionTypeClass(transaction)">
                <svg v-if="isAchat(transaction)" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
                </svg>
                <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
                </svg>
              </div>

              <div class="transaction-details">
                <div class="transaction-main">
                  <span class="transaction-type">{{ getTransactionTypeLabel(transaction) }}</span>
                  <span class="transaction-crypto">
                    {{ transaction.cryptoMonnaie?.nom || 'Crypto' }}
                    <small>({{ transaction.cryptoMonnaie?.symbole || transaction.cryptoMonnaie?.symbol || '???' }})</small>
                  </span>
                </div>
                <div class="transaction-meta">
                  <span class="transaction-date">{{ formatDate(transaction.date || transaction.dateTransaction) }}</span>
                  <span class="transaction-quantity">{{ formatNumber(transaction.nombre ?? transaction.quantite ?? 0) }} unités</span>
                </div>
              </div>

              <div class="transaction-amount" :class="getTransactionTypeClass(transaction)">
                <span class="amount-sign">{{ isAchat(transaction) ? '-' : '+' }}</span>
                {{ formatCurrency(transaction.montantTotal) }}
              </div>
            </div>
          </div>
        </section>
      </div>
    </main>
  </div>
</template>

<script>
import { store } from '@/store.js';
import apiFetch from '@/WrapperAppelApi';

export default {
  name: 'PortefeuilleView',
  data() {
    return {
      store,
      activeTab: 'actifs',
      tabs: [
        { id: 'actifs', label: 'Mes Actifs' },
        { id: 'transaction', label: 'Transaction' },
        { id: 'transactions', label: 'Historique' }
      ],
      
      // Données du portefeuille
      portefeuille: null,
      actifs: [],
      transactions: [],
      cryptoList: [],
      cryptoPrices: {},
      
      // États de chargement
      loadingPortefeuille: true,
      loadingActifs: true,
      loadingTransactions: true,
      loadingTransaction: false,
      
      // Formulaire de transaction
      transactionForm: {
        typeTransaction: 'ACHAT',
        cryptoMonnaieName: '',
        nombre: null
      },
      selectedCryptoPrice: null,
      transactionMessage: '',
      transactionSuccess: false,
      
      // Configuration des cryptos
      CRYPTO_CONFIG: {
        'BTC': { color: '#f7931a', gradient: 'linear-gradient(135deg, #f7931a, #ff6b00)', icon: '₿' },
        'ETH': { color: '#627eea', gradient: 'linear-gradient(135deg, #627eea, #3c3c3d)', icon: 'Ξ' },
        'ADA': { color: '#0033ad', gradient: 'linear-gradient(135deg, #0033ad, #0052ff)', icon: '₳' },
        'SOL': { color: '#00ffa3', gradient: 'linear-gradient(135deg, #00ffa3, #dc1fff)', icon: '◎' },
        'DOT': { color: '#e6007a', gradient: 'linear-gradient(135deg, #e6007a, #552bbf)', icon: '●' },
        'XRP': { color: '#23292f', gradient: 'linear-gradient(135deg, #23292f, #00aae4)', icon: 'X' },
        'USDT': { color: '#26a17b', gradient: 'linear-gradient(135deg, #26a17b, #1a8a6a)', icon: '₮' },
        'USDC': { color: '#2775ca', gradient: 'linear-gradient(135deg, #2775ca, #1a5fb4)', icon: '$' },
        'BNB': { color: '#f3ba2f', gradient: 'linear-gradient(135deg, #f3ba2f, #d69e2e)', icon: 'B' }
      }
    };
  },

  computed: {
    actifsWithDetails() {
      return this.actifs.map(actif => {
        // Gérer les différents noms possibles retournés par le backend
        const cryptoObj = actif.cryptoMonnaie || actif.crypto;
        const symbol = cryptoObj?.symbole || cryptoObj?.symbol;
        const cryptoNom = cryptoObj?.nom;
        const quantite = actif.quantite ?? actif.possede ?? 0;
        const prixAchatMoyen = actif.prixAchatMoyen ?? 0;
        
        const currentPrice = this.cryptoPrices[cryptoNom] || 0;
        const totalValue = quantite * currentPrice;
        const costBasis = quantite * prixAchatMoyen;
        const profit = totalValue - costBasis;
        const profitPercent = costBasis > 0 ? ((totalValue - costBasis) / costBasis) * 100 : 0;
        
        return {
          ...actif,
          cryptoMonnaie: {
            ...cryptoObj,
            symbol: symbol,
            nom: cryptoNom
          },
          quantite: quantite,
          prixAchatMoyen: prixAchatMoyen,
          currentPrice,
          totalValue,
          profit,
          profitPercent
        };
      });
    },

    totalAssetsValue() {
      return this.actifsWithDetails.reduce((sum, actif) => sum + (actif.totalValue || 0), 0);
    },

    totalProfitLoss() {
      return this.actifsWithDetails.reduce((sum, actif) => sum + (actif.profit || 0), 0);
    },

    transactionTotal() {
      return (this.transactionForm.nombre || 0) * (this.selectedCryptoPrice || 0);
    },

    canExecuteTransaction() {
      if (!this.transactionForm.cryptoMonnaieName || !this.transactionForm.nombre || this.transactionForm.nombre <= 0) {
        return false;
      }
      
      if (this.transactionForm.typeTransaction === 'ACHAT') {
        return this.transactionTotal <= (this.portefeuille?.solde || 0);
      }
      
      // Pour la vente, vérifier si l'utilisateur a assez d'actifs
      const actif = this.actifsWithDetails.find(a => a.cryptoMonnaie?.nom === this.transactionForm.cryptoMonnaieName);
      return actif && actif.quantite >= this.transactionForm.nombre;
    },

    sortedTransactions() {
      return [...this.transactions].sort((a, b) => {
        const dateA = new Date(a.date || a.dateTransaction);
        const dateB = new Date(b.date || b.dateTransaction);
        return dateB - dateA;
      });
    }
  },

  methods: {
    // Helpers pour les transactions
    getTransactionTypeClass(transaction) {
      const type = (transaction.typeTransaction || '').toLowerCase();
      return type === 'achat' ? 'achat' : 'vente';
    },

    getTransactionTypeLabel(transaction) {
      const type = (transaction.typeTransaction || '').toUpperCase();
      return type === 'ACHAT' ? 'ACHAT' : 'VENTE';
    },

    isAchat(transaction) {
      const type = (transaction.typeTransaction || '').toLowerCase();
      return type === 'achat';
    },

    getActifKey(actif) {
      const crypto = actif.cryptoMonnaie || actif.crypto;
      return crypto?.idCrypto || crypto?.nom || Math.random();
    },

    // Formatage
    formatCurrency(value) {
      return new Intl.NumberFormat('fr-FR', {
        style: 'currency',
        currency: 'USD',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      }).format(value || 0);
    },

    formatNumber(value) {
      if (value === null || value === undefined || isNaN(value)) return '0';
      if (value >= 1) {
        return new Intl.NumberFormat('fr-FR', {
          minimumFractionDigits: 2,
          maximumFractionDigits: 4
        }).format(value);
      }
      return new Intl.NumberFormat('fr-FR', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 8
      }).format(value);
    },

    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return new Intl.DateTimeFormat('fr-FR', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      }).format(date);
    },

    // Configuration crypto
    getCryptoIcon(symbol) {
      return this.CRYPTO_CONFIG[symbol]?.icon || symbol?.charAt(0) || '?';
    },

    getCryptoGradient(symbol) {
      return this.CRYPTO_CONFIG[symbol]?.gradient || this.generateGradient(symbol);
    },

    generateGradient(symbol) {
      if (!symbol) return 'linear-gradient(135deg, #6366f1, #8b5cf6)';
      let hash = 0;
      for (let i = 0; i < symbol.length; i++) {
        hash = symbol.charCodeAt(i) + ((hash << 5) - hash);
      }
      const h = Math.abs(hash) % 360;
      return `linear-gradient(135deg, hsl(${h}, 70%, 50%), hsl(${(h + 40) % 360}, 70%, 40%))`;
    },

    getAssetCardStyle(actif) {
      const symbol = actif.cryptoMonnaie?.symbol;
      const color = this.CRYPTO_CONFIG[symbol]?.color || this.stringToColor(symbol);
      return {
        '--accent-color': color,
        '--accent-glow': `${color}33`
      };
    },

    stringToColor(str) {
      if (!str) return '#6366f1';
      let hash = 0;
      for (let i = 0; i < str.length; i++) {
        hash = str.charCodeAt(i) + ((hash << 5) - hash);
      }
      const h = Math.abs(hash) % 360;
      return `hsl(${h}, 70%, 55%)`;
    },

    // Chargement des données
    async loadPortefeuille() {
      this.loadingPortefeuille = true;
      try {
        const response = await apiFetch('https://localhost:32080/getPortefeuille', {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });

        if (response.ok) {
          this.portefeuille = await response.json();
        } else {
          console.error('Erreur chargement portefeuille:', response.status);
        }
      } catch (error) {
        console.error('Erreur réseau portefeuille:', error);
      } finally {
        this.loadingPortefeuille = false;
      }
    },

    async loadActifs() {
      this.loadingActifs = true;
      try {
        const response = await apiFetch('https://localhost:32080/getActif', {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });

        if (response.ok) {
          this.actifs = await response.json();
          await this.loadCryptoPrices();
        }
      } catch (error) {
        console.error('Erreur chargement actifs:', error);
      } finally {
        this.loadingActifs = false;
      }
    },

    async loadTransactions() {
      this.loadingTransactions = true;
      try {
        const response = await apiFetch('https://localhost:32080/getAllTransactions', {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });

        if (response.ok) {
          this.transactions = await response.json();
        }
      } catch (error) {
        console.error('Erreur chargement transactions:', error);
      } finally {
        this.loadingTransactions = false;
      }
    },

    async loadCryptoList() {
      try {
        const response = await apiFetch('https://localhost:32080/getAllCryptoNamesAndSymbol', {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          }
        });

        if (response.ok) {
          const names = await response.json();
          this.cryptoList = names.map(info => ({ symbol: info[1], name: info[0] }));
        }
      } catch (error) {
        console.error('Erreur chargement liste crypto:', error);
      }
    },

    async loadCryptoPrices() {
      const cryptoNames = [...new Set([
        ...this.actifs.map(a => (a.cryptoMonnaie || a.crypto)?.nom).filter(Boolean),
        ...this.cryptoList.map(c => c.name)
      ])];

      for (const name of cryptoNames) {
        try {
          const response = await apiFetch(`https://localhost:32080/getInfoCrypto/${name}?limit=1`, {
            method: 'GET',
            headers: {
              'Authorization': `Bearer ${this.store.token}`,
              'Content-Type': 'application/json'
            }
          });

          if (response.ok) {
            const data = await response.json();
            if (data && data.length > 0) {
              this.cryptoPrices[name] = data[0].prixUSD;
            }
          }
        } catch (error) {
          console.error(`Erreur chargement prix ${name}:`, error);
        }
      }
    },

    async updateSelectedCryptoPrice() {
      if (!this.transactionForm.cryptoMonnaieName) {
        this.selectedCryptoPrice = null;
        return;
      }

      if (this.cryptoPrices[this.transactionForm.cryptoMonnaieName]) {
        this.selectedCryptoPrice = this.cryptoPrices[this.transactionForm.cryptoMonnaieName];
        return;
      }

      try {
        const response = await apiFetch(
          `https://localhost:32080/getInfoCrypto/${this.transactionForm.cryptoMonnaieName}?limit=1`,
          {
            method: 'GET',
            headers: {
              'Authorization': `Bearer ${this.store.token}`,
              'Content-Type': 'application/json'
            }
          }
        );

        if (response.ok) {
          const data = await response.json();
          if (data && data.length > 0) {
            this.selectedCryptoPrice = data[0].prixUSD;
            this.cryptoPrices[this.transactionForm.cryptoMonnaieName] = data[0].prixUSD;
          }
        }
      } catch (error) {
        console.error('Erreur chargement prix:', error);
      }
    },

    // Actions
    async executeTransaction() {
      if (!this.canExecuteTransaction) return;

      this.loadingTransaction = true;
      this.transactionMessage = '';
      this.transactionSuccess = false;

      try {
        const response = await apiFetch('https://localhost:32080/newTransaction', {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${this.store.token}`,
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(this.transactionForm)
        });

        if (response.ok) {
          this.transactionSuccess = true;
          this.transactionMessage = `Transaction effectuée avec succès !`;
          this.transactionForm.nombre = null;
          
          await Promise.all([
            this.loadPortefeuille(),
            this.loadActifs(),
            this.loadTransactions()
          ]);
        } else {
          const errorData = await response.text();
          this.transactionMessage = errorData || 'Erreur lors de la transaction';
        }
      } catch (error) {
        this.transactionMessage = 'Erreur de connexion au serveur';
        console.error('Erreur transaction:', error);
      } finally {
        this.loadingTransaction = false;
      }
    },

    prepareTransaction(type, crypto) {
      this.transactionForm.typeTransaction = type;
      if (crypto) {
        this.transactionForm.cryptoMonnaieName = crypto.nom;
        this.selectedCryptoPrice = this.cryptoPrices[crypto.nom] || null;
      }
      this.activeTab = 'transaction';
    },

    setQuickAmount(percentage) {
      if (this.transactionForm.typeTransaction === 'ACHAT') {
        if (this.selectedCryptoPrice && this.portefeuille?.solde) {
          const maxQuantity = this.portefeuille.solde / this.selectedCryptoPrice;
          this.transactionForm.nombre = parseFloat((maxQuantity * percentage).toFixed(8));
        }
      } else {
        const actif = this.actifsWithDetails.find(a => a.cryptoMonnaie?.nom === this.transactionForm.cryptoMonnaieName);
        if (actif) {
          this.transactionForm.nombre = parseFloat((actif.quantite * percentage).toFixed(8));
        }
      }
    },

    async refreshActifs() {
      await this.loadActifs();
    },

    async refreshTransactions() {
      await this.loadTransactions();
    }
  },

  async mounted() {
    if (!this.store.isLoggedIn) {
      this.$router.push('/login');
      return;
    }

    await Promise.all([
      this.loadPortefeuille(),
      this.loadCryptoList(),
      this.loadActifs(),
      this.loadTransactions()
    ]);
  }
};
</script>

<style scoped src="@/assets/portefeuille.css"></style>