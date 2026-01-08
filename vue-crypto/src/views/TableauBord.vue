<template>
  <div class="dashboard-page">
    <div class="background-effects">
      <div class="grid-overlay"></div>
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>
      <div class="glow glow-3"></div>
    </div>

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
          <p class="subtitle">Suivez vos cryptomonnaies favorites et gérez vos alertes</p>
        </div>

        <div class="header-stats">
          <div class="stat-badge">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
            </svg>
            {{ favoris.length }} favoris
          </div>
          <div class="stat-badge alerts" :class="{ 'has-alerts': unreadNotificationsCount > 0 }">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
              <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
            </svg>
            {{ unreadNotificationsCount }} notification{{ unreadNotificationsCount > 1 ? 's' : '' }}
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

      <div class="dashboard-tabs">
        <button @click="activeTab = 'favoris'" :class="['tab-btn', { active: activeTab === 'favoris' }]">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
          </svg>
          Favoris
        </button>
        <button @click="activeTab = 'alertes'" :class="['tab-btn', { active: activeTab === 'alertes' }]">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
            <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
          </svg>
          Alertes
          <span v-if="activeAlertsCount > 0" class="tab-badge">{{ activeAlertsCount }}</span>
        </button>
        <button @click="activeTab = 'notifications'" :class="['tab-btn', { active: activeTab === 'notifications' }]">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 17H2a3 3 0 0 0 3-3V9a7 7 0 0 1 14 0v5a3 3 0 0 0 3 3zm-8.27 4a2 2 0 0 1-3.46 0"></path>
          </svg>
          Notifications
          <span v-if="unreadNotificationsCount > 0" class="tab-badge urgent">{{ unreadNotificationsCount }}</span>
        </button>
      </div>
    </header>

    <main class="dashboard-content">
      <!-- ONGLET FAVORIS -->
      <section v-if="activeTab === 'favoris'" class="tab-content">
        <div v-if="!loading && favoris.length === 0" class="empty-state">
          <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
            <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
          </svg>
          <h2>Aucun favori</h2>
          <p>Ajoutez des cryptomonnaies à vos favoris depuis la page de détails.</p>
          <router-link to="/details" class="cta-btn">Explorer les cryptos</router-link>
        </div>

        <div v-else class="favorites-table-container">
          <div class="table-header">
            <h2>Mes Cryptos Favorites</h2>
          </div>

          <div v-if="loading" class="loading-state">
            <div class="spinner"></div>
            <p>Chargement...</p>
          </div>

          <div v-else class="table-wrapper">
            <table class="favorites-table">
              <thead>
                <tr>
                  <th>Crypto</th>
                  <th>Prix</th>
                  <th>Variation 24h</th>
                  <th>Volume 24h</th>
                  <th>Market Cap</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in favoritesWithData" :key="item.crypto.idCrypto" class="crypto-row">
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
                  <td class="td-price">${{ formatPrice(item.data?.prixUSD || 0) }}</td>
                  <td class="td-change">
                    <span :class="['change-badge', (item.data?.variation || 0) >= 0 ? 'positive' : 'negative']">
                      {{ (item.data?.variation || 0) >= 0 ? '+' : '' }}{{ (item.data?.variation || 0).toFixed(2) }}%
                    </span>
                  </td>
                  <td>${{ formatLargeNumber(item.data?.volumeEchange || 0) }}</td>
                  <td>${{ formatLargeNumber((item.data?.prixUSD || 0) * (item.data?.stock || 0)) }}</td>
                  <td class="td-actions">
                    <div class="action-buttons">
                      <button @click="openCreateAlertModal(item.crypto, item.data)" class="action-btn alert" title="Créer une alerte">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                          <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
                        </svg>
                      </button>
                      <router-link :to="`/details`" class="action-btn view" title="Voir détails">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                          <circle cx="12" cy="12" r="3"></circle>
                        </svg>
                      </router-link>
                      <button @click="removeFavori(item.crypto.nom)" class="action-btn remove" title="Retirer des favoris">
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
      </section>

      <!-- ONGLET ALERTES -->
      <section v-if="activeTab === 'alertes'" class="tab-content">
        <div class="alertes-section">
          <div class="section-header">
            <h2>Mes Alertes</h2>
            <button @click="showCreateAlertModal = true" class="create-alert-btn">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              Nouvelle Alerte
            </button>
          </div>

          <div v-if="alertes.length === 0" class="empty-state small">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
              <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
              <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
            </svg>
            <h3>Aucune alerte configurée</h3>
            <p>Créez des alertes pour être notifié des changements de prix.</p>
          </div>

          <div v-else class="alertes-list">
            <div v-for="alerte in alertes" :key="alerte.idAlerte" :class="['alerte-card', { 'inactive': !alerte.active, 'triggered': alerte.declenchee }]">
              <div class="alerte-header">
                <div class="alerte-crypto">
                  <span class="crypto-icon" :style="{ color: getCryptoColor(alerte.cryptoMonnaie.symbole) }">
                    {{ getCryptoIcon(alerte.cryptoMonnaie.symbole) }}
                  </span>
                  <div>
                    <span class="crypto-name">{{ alerte.cryptoMonnaie.nom }}</span>
                    <span class="crypto-symbol">{{ alerte.cryptoMonnaie.symbole }}</span>
                  </div>
                </div>
                <div class="alerte-status">
                  <span v-if="alerte.declenchee" class="status-badge triggered">Déclenchée</span>
                  <span v-else-if="alerte.active" class="status-badge active">Active</span>
                  <span v-else class="status-badge inactive">Inactive</span>
                </div>
              </div>

              <div class="alerte-condition">
                <span class="condition-text">{{ formatCondition(alerte) }}</span>
              </div>

              <div class="alerte-meta">
                <span class="meta-item">Créée le {{ formatDate(alerte.dateCreation) }}</span>
              </div>

              <div class="alerte-actions">
                <button @click="toggleAlerte(alerte.idAlerte)" class="action-btn toggle" :title="alerte.active ? 'Désactiver' : 'Activer'">
                  <svg v-if="alerte.active" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                  </svg>
                  <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                    <path d="M7 11V7a5 5 0 0 1 9.9-1"></path>
                  </svg>
                </button>
                <button @click="deleteAlerte(alerte.idAlerte)" class="action-btn remove" title="Supprimer">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="3 6 5 6 21 6"></polyline>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                  </svg>
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- ONGLET NOTIFICATIONS -->
      <section v-if="activeTab === 'notifications'" class="tab-content">
        <div class="notifications-section">
          <div class="section-header">
            <h2>Notifications</h2>
            <div class="notification-actions" v-if="notifications.length > 0">
              <button @click="markAllAsRead" class="secondary-btn">Tout marquer comme lu</button>
              <button @click="clearReadNotifications" class="secondary-btn danger">Supprimer les lues</button>
            </div>
          </div>

          <div v-if="notifications.length === 0" class="empty-state small">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
              <path d="M22 17H2a3 3 0 0 0 3-3V9a7 7 0 0 1 14 0v5a3 3 0 0 0 3 3zm-8.27 4a2 2 0 0 1-3.46 0"></path>
            </svg>
            <h3>Aucune notification</h3>
            <p>Vos alertes déclenchées apparaîtront ici.</p>
          </div>

          <div v-else class="notifications-list">
            <div v-for="notification in notifications" :key="notification.idNotification" :class="['notification-card', { 'unread': !notification.lue }]" @click="markAsRead(notification.idNotification)">
              <div class="notification-icon" :class="{ 'unread': !notification.lue }">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                  <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
                </svg>
              </div>
              <div class="notification-content">
                <p class="notification-message">{{ notification.message }}</p>
                <span class="notification-date">{{ formatDateTime(notification.dateCreation) }}</span>
              </div>
              <button @click.stop="deleteNotification(notification.idNotification)" class="notification-delete">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                  <line x1="6" y1="6" x2="18" y2="18"></line>
                </svg>
              </button>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- MODAL CRÉATION ALERTE -->
    <div v-if="showCreateAlertModal" class="modal-overlay" @click.self="closeCreateAlertModal">
      <div class="modal-container">
        <div class="modal-header">
          <h3>Créer une Alerte</h3>
          <button @click="closeCreateAlertModal" class="modal-close">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>

        <form @submit.prevent="createAlerte" class="modal-form">
          <div class="form-group">
            <label>Cryptomonnaie</label>
            <div class="select-wrapper">
              <select v-model="newAlerte.cryptoName" required>
                <option value="" disabled>Sélectionner une crypto</option>
                <option v-for="crypto in cryptoList" :key="crypto.name" :value="crypto.name">
                  {{ getCryptoIcon(crypto.symbol) }} {{ crypto.name }} ({{ crypto.symbol }})
                </option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label>Surveiller</label>
            <div class="radio-group">
              <label class="radio-option">
                <input type="radio" v-model="newAlerte.typeMetrique" value="PRIX" />
                <span class="radio-label">Prix</span>
              </label>
              <label class="radio-option">
                <input type="radio" v-model="newAlerte.typeMetrique" value="VOLUME" />
                <span class="radio-label">Volume</span>
              </label>
              <label class="radio-option">
                <input type="radio" v-model="newAlerte.typeMetrique" value="VARIATION" />
                <span class="radio-label">Variation</span>
              </label>
            </div>
          </div>

          <div class="form-group">
            <label>Condition</label>
            <div class="radio-group">
              <label class="radio-option">
                <input type="radio" v-model="newAlerte.typeCondition" value="SUPERIEUR" />
                <span class="radio-label">Supérieur à</span>
              </label>
              <label class="radio-option">
                <input type="radio" v-model="newAlerte.typeCondition" value="INFERIEUR" />
                <span class="radio-label">Inférieur à</span>
              </label>
              <label class="radio-option">
                <input type="radio" v-model="newAlerte.typeCondition" value="VARIATION_HAUSSE" />
                <span class="radio-label">Hausse de %</span>
              </label>
              <label class="radio-option">
                <input type="radio" v-model="newAlerte.typeCondition" value="VARIATION_BAISSE" />
                <span class="radio-label">Baisse de %</span>
              </label>
            </div>
          </div>

          <div class="form-group">
            <label>{{ getSeuilLabel() }}</label>
            <div class="input-with-unit">
              <input type="number" v-model.number="newAlerte.seuilValeur" step="any" min="0" required placeholder="0.00" />
              <span class="unit">{{ getSeuilUnit() }}</span>
            </div>
            <p class="form-hint" v-if="selectedCryptoPrice && newAlerte.typeMetrique === 'PRIX'">
              Prix actuel: ${{ formatPrice(selectedCryptoPrice) }}
            </p>
          </div>

          <div class="form-group">
            <label>Message personnalisé (optionnel)</label>
            <input type="text" v-model="newAlerte.messagePersonnalise" placeholder="Ex: Vendre immédiatement !" maxlength="200" />
          </div>

          <div v-if="alerteError" class="form-error">{{ alerteError }}</div>

          <div class="modal-actions">
            <button type="button" @click="closeCreateAlertModal" class="btn-secondary">Annuler</button>
            <button type="submit" class="btn-primary" :disabled="creatingAlerte">
              <span v-if="creatingAlerte">Création...</span>
              <span v-else>Créer l'alerte</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { store } from '@/store.js';
import apiFetch from '@/WrapperAppelApi';

export default {
  name: 'TableauBordView',
  data() {
    return {
      store,
      activeTab: 'favoris',
      favoris: [],
      alertes: [],
      notifications: [],
      cryptoList: [],
      cryptoDataMap: {},
      loading: true,
      showCreateAlertModal: false,
      creatingAlerte: false,
      alerteError: '',
      selectedCryptoPrice: null,
      newAlerte: {
        cryptoName: '',
        typeCondition: 'SUPERIEUR',
        typeMetrique: 'PRIX',
        seuilValeur: null,
        valeurReference: null,
        messagePersonnalise: ''
      },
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
        data: this.cryptoDataMap[fav.cryptoMonnaie.nom] || null
      }));
    },
    activeAlertsCount() {
      return this.alertes.filter(a => a.active && !a.declenchee).length;
    },
    unreadNotificationsCount() {
      return this.notifications.filter(n => !n.lue).length;
    }
  },
  watch: {
    'newAlerte.cryptoName': async function(newVal) {
      if (newVal) await this.loadCryptoPrice(newVal);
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
      if (value < 0.01) return value.toLocaleString('en-US', { minimumFractionDigits: 6, maximumFractionDigits: 8 });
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
    formatDate(dateString) {
      if (!dateString) return '';
      return new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(dateString));
    },
    formatDateTime(dateString) {
      if (!dateString) return '';
      return new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' }).format(new Date(dateString));
    },
    formatCondition(alerte) {
      const metrique = alerte.typeMetrique === 'PRIX' ? 'Prix' : alerte.typeMetrique === 'VOLUME' ? 'Volume' : 'Variation';
      switch (alerte.typeCondition) {
        case 'SUPERIEUR': return metrique + ' > $' + this.formatPrice(alerte.seuilValeur);
        case 'INFERIEUR': return metrique + ' < $' + this.formatPrice(alerte.seuilValeur);
        case 'VARIATION_HAUSSE': return 'Hausse de ' + alerte.seuilValeur + '% depuis $' + this.formatPrice(alerte.valeurReference);
        case 'VARIATION_BAISSE': return 'Baisse de ' + alerte.seuilValeur + '% depuis $' + this.formatPrice(alerte.valeurReference);
        default: return '';
      }
    },
    getSeuilLabel() {
      if (this.newAlerte.typeCondition === 'VARIATION_HAUSSE' || this.newAlerte.typeCondition === 'VARIATION_BAISSE') {
        return 'Pourcentage de variation';
      }
      return 'Valeur seuil';
    },
    getSeuilUnit() {
      if (this.newAlerte.typeCondition === 'VARIATION_HAUSSE' || this.newAlerte.typeCondition === 'VARIATION_BAISSE') {
        return '%';
      }
      return this.newAlerte.typeMetrique === 'PRIX' ? '$' : '';
    },
    async loadFavoris() {
      try {
        const response = await apiFetch('https://localhost:32080/favoris', {
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) this.favoris = await response.json();
      } catch (error) { console.error('Erreur chargement favoris:', error); }
    },
    async loadAlertes() {
      try {
        const response = await apiFetch('https://localhost:32080/alertes', {
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) this.alertes = await response.json();
      } catch (error) { console.error('Erreur chargement alertes:', error); }
    },
    async loadNotifications() {
      try {
        const response = await apiFetch('https://localhost:32080/notifications', {
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) this.notifications = await response.json();
      } catch (error) { console.error('Erreur chargement notifications:', error); }
    },
    async loadCryptoList() {
      try {
        const response = await apiFetch('https://localhost:32080/getAllCryptoNamesAndSymbol', {
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) {
          const data = await response.json();
          this.cryptoList = data.map(item => ({ name: item[0], symbol: item[1] }));
        }
      } catch (error) { console.error('Erreur chargement liste crypto:', error); }
    },
    async loadCryptoData(cryptoName) {
      try {
        const response = await apiFetch('https://localhost:32080/getInfoCrypto/' + cryptoName + '?limit=1', {
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) {
          const data = await response.json();
          if (data && data.length > 0) this.cryptoDataMap[cryptoName] = data[0];
        }
      } catch (error) { console.error('Erreur chargement data ' + cryptoName + ':', error); }
    },
    async loadCryptoPrice(cryptoName) {
      try {
        const response = await apiFetch('https://localhost:32080/getInfoCrypto/' + cryptoName + '?limit=1', {
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) {
          const data = await response.json();
          if (data && data.length > 0) {
            this.selectedCryptoPrice = data[0].prixUSD;
            this.newAlerte.valeurReference = data[0].prixUSD;
          }
        }
      } catch (error) { console.error('Erreur chargement prix:', error); }
    },
    async loadAllData() {
      this.loading = true;
      try {
        await Promise.all([this.loadFavoris(), this.loadAlertes(), this.loadNotifications(), this.loadCryptoList()]);
        for (const fav of this.favoris) {
          await this.loadCryptoData(fav.cryptoMonnaie.nom);
        }
      } catch (error) { console.error('Erreur chargement données:', error); }
      finally { this.loading = false; }
    },
    async refreshAll() { await this.loadAllData(); },
    async removeFavori(cryptoName) {
      try {
        const response = await apiFetch('https://localhost:32080/favoris/remove', {
          method: 'POST',
          headers: { 'Authorization': 'Bearer ' + this.store.token, 'Content-Type': 'application/json' },
          body: JSON.stringify({ cryptoName })
        });
        if (response.ok) this.favoris = this.favoris.filter(f => f.cryptoMonnaie.nom !== cryptoName);
      } catch (error) { console.error('Erreur suppression favori:', error); }
    },
    openCreateAlertModal(crypto = null, data = null) {
      this.showCreateAlertModal = true;
      this.alerteError = '';
      if (crypto) {
        this.newAlerte.cryptoName = crypto.nom;
        if (data) {
          this.selectedCryptoPrice = data.prixUSD;
          this.newAlerte.valeurReference = data.prixUSD;
        }
      }
    },
    closeCreateAlertModal() {
      this.showCreateAlertModal = false;
      this.alerteError = '';
      this.newAlerte = { cryptoName: '', typeCondition: 'SUPERIEUR', typeMetrique: 'PRIX', seuilValeur: null, valeurReference: null, messagePersonnalise: '' };
      this.selectedCryptoPrice = null;
    },
    async createAlerte() {
      if (!this.newAlerte.cryptoName || !this.newAlerte.seuilValeur) {
        this.alerteError = 'Veuillez remplir tous les champs obligatoires';
        return;
      }
      this.creatingAlerte = true;
      this.alerteError = '';
      try {
        const response = await apiFetch('https://localhost:32080/alertes/create', {
          method: 'POST',
          headers: { 'Authorization': 'Bearer ' + this.store.token, 'Content-Type': 'application/json' },
          body: JSON.stringify({
            cryptoName: this.newAlerte.cryptoName,
            typeCondition: this.newAlerte.typeCondition,
            typeMetrique: this.newAlerte.typeMetrique,
            seuilValeur: this.newAlerte.seuilValeur,
            valeurReference: this.newAlerte.valeurReference || this.selectedCryptoPrice,
            messagePersonnalise: this.newAlerte.messagePersonnalise
          })
        });
        if (response.ok) {
          const alerte = await response.json();
          this.alertes.unshift(alerte);
          this.closeCreateAlertModal();
        } else {
          const error = await response.text();
          this.alerteError = error || 'Erreur lors de la création';
        }
      } catch (error) {
        this.alerteError = 'Erreur de connexion';
        console.error('Erreur création alerte:', error);
      } finally { this.creatingAlerte = false; }
    },
    async toggleAlerte(alerteId) {
      try {
        const response = await apiFetch('https://localhost:32080/alertes/toggle/' + alerteId, {
          method: 'POST',
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) {
          const updatedAlerte = await response.json();
          const index = this.alertes.findIndex(a => a.idAlerte === alerteId);
          if (index !== -1) this.alertes[index] = updatedAlerte;
        }
      } catch (error) { console.error('Erreur toggle alerte:', error); }
    },
    async deleteAlerte(alerteId) {
      try {
        const response = await apiFetch('https://localhost:32080/alertes/' + alerteId, {
          method: 'DELETE',
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) this.alertes = this.alertes.filter(a => a.idAlerte !== alerteId);
      } catch (error) { console.error('Erreur suppression alerte:', error); }
    },
    async markAsRead(notificationId) {
      const notification = this.notifications.find(n => n.idNotification === notificationId);
      if (notification && !notification.lue) {
        try {
          const response = await apiFetch('https://localhost:32080/notifications/read/' + notificationId, {
            method: 'POST',
            headers: { 'Authorization': 'Bearer ' + this.store.token }
          });
          if (response.ok) notification.lue = true;
        } catch (error) { console.error('Erreur marquage notification:', error); }
      }
    },
    async markAllAsRead() {
      try {
        const response = await apiFetch('https://localhost:32080/notifications/read-all', {
          method: 'POST',
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) this.notifications.forEach(n => n.lue = true);
      } catch (error) { console.error('Erreur marquage notifications:', error); }
    },
    async deleteNotification(notificationId) {
      try {
        const response = await apiFetch('https://localhost:32080/notifications/' + notificationId, {
          method: 'DELETE',
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) this.notifications = this.notifications.filter(n => n.idNotification !== notificationId);
      } catch (error) { console.error('Erreur suppression notification:', error); }
    },
    async clearReadNotifications() {
      try {
        const response = await apiFetch('https://localhost:32080/notifications/clear-read', {
          method: 'DELETE',
          headers: { 'Authorization': 'Bearer ' + this.store.token }
        });
        if (response.ok) this.notifications = this.notifications.filter(n => !n.lue);
      } catch (error) { console.error('Erreur suppression notifications:', error); }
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