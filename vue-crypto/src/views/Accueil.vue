<template>
  <div class="home-container">
    <!-- Background blobs -->
    <div class="background-blobs">
      <div class="blob blob-1"></div>
      <div class="blob blob-2"></div>
      <div class="blob blob-3"></div>
    </div>

    <!-- Hero Section -->
    <section class="hero-section">
      <div class="hero-content">
        <div class="hero-badge">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"></polygon>
          </svg>
          <span>Données en temps réel</span>
        </div>

        <h1 class="hero-title">Maîtrisez le Marché Crypto</h1>

        <p class="hero-subtitle">
          Suivez l'évolution des cryptomonnaies en temps réel et anticipez les tendances 
          avec nos prévisions basées sur l'IA
        </p>

        <div class="hero-buttons">
          <button class="btn-primary">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
              <polyline points="17 6 23 6 23 12"></polyline>
            </svg>
            Commencer
          </button>
          <button class="btn-secondary">En savoir plus</button>
        </div>
      </div>
    </section>

    <!-- Crypto Cards Grid -->
    <section class="crypto-section">
      <h2 class="section-title">Cryptomonnaies Populaires</h2>

      <div class="crypto-grid">
        <div 
          v-for="(crypto, index) in cryptoData" 
          :key="crypto.id"
          class="crypto-card"
          :style="{ animationDelay: `${index * 0.1}s` }"
        >
          <div class="crypto-header">
            <div class="crypto-info">
              <div class="crypto-icon" :style="{ background: `${crypto.color}20`, color: crypto.color }">
                {{ crypto.icon }}
              </div>
              <div>
                <div class="crypto-name">{{ crypto.name }}</div>
                <div class="crypto-symbol">{{ crypto.symbol }}</div>
              </div>
            </div>
            <div class="crypto-change" :class="crypto.change >= 0 ? 'positive' : 'negative'">
              <svg v-if="crypto.change >= 0" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
                <polyline points="17 6 23 6 23 12"></polyline>
              </svg>
              <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
                <polyline points="17 18 23 18 23 12"></polyline>
              </svg>
              {{ Math.abs(crypto.change) }}%
            </div>
          </div>

          <div class="crypto-price">
            ${{ formatPrice(crypto.price) }}
          </div>

          <div class="crypto-chart">
            <div 
              v-for="i in 20" 
              :key="i"
              class="chart-bar"
              :class="crypto.change >= 0 ? 'positive-bar' : 'negative-bar'"
              :style="{ 
                height: `${20 + Math.random() * 80}%`,
                opacity: 0.3 + Math.random() * 0.5
              }"
            ></div>
          </div>

          <button class="crypto-details-btn" :style="{ borderColor: crypto.color, color: crypto.color }">
            Voir les détails
          </button>
        </div>
      </div>
    </section>

    <!-- Features Section -->
    <section class="features-section">
      <h2 class="section-title">Pourquoi Nous Choisir</h2>

      <div class="features-grid">
        <div 
          v-for="(feature, index) in features" 
          :key="index"
          class="feature-card"
          :style="{ animationDelay: `${0.6 + index * 0.1}s` }"
        >
          <div class="feature-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" v-html="feature.svgPath"></svg>
          </div>
          <h3 class="feature-title">{{ feature.title }}</h3>
          <p class="feature-desc">{{ feature.desc }}</p>
        </div>
      </div>
    </section>

    <!-- CTA Section -->
    <section class="cta-section">
      <div class="cta-card">
        <h2 class="cta-title">Prêt à Commencer ?</h2>
        <p class="cta-subtitle">
          Rejoignez des milliers d'investisseurs qui font confiance à notre plateforme 
          pour leurs décisions crypto
        </p>
        <button class="btn-cta">Créer un compte gratuitement</button>
      </div>
    </section>
  </div>
</template>

<script>
export default {
  name: 'AccueilView',
  data() {
    return {
      cryptoData: [
        { id: 1, name: 'Bitcoin', symbol: 'BTC', price: 43250.50, change: 2.5, icon: '₿', color: '#f7931a' },
        { id: 2, name: 'Ethereum', symbol: 'ETH', price: 2280.75, change: -1.2, icon: 'Ξ', color: '#627eea' },
        { id: 3, name: 'Cardano', symbol: 'ADA', price: 0.58, change: 5.8, icon: '₳', color: '#0033ad' },
        { id: 4, name: 'Solana', symbol: 'SOL', price: 98.32, change: 3.4, icon: '◎', color: '#00d4aa' },
        { id: 5, name: 'Polkadot', symbol: 'DOT', price: 7.42, change: -0.8, icon: '●', color: '#e6007a' },
        { id: 6, name: 'Ripple', symbol: 'XRP', price: 0.62, change: 1.9, icon: 'X', color: '#23292f' }
      ],
      features: [
        { 
          svgPath: '<polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>',
          title: 'Temps Réel', 
          desc: 'Données actualisées en continu' 
        },
        { 
          svgPath: '<line x1="12" y1="20" x2="12" y2="10"></line><line x1="18" y1="20" x2="18" y2="4"></line><line x1="6" y1="20" x2="6" y2="16"></line>',
          title: 'Analyses', 
          desc: 'Prévisions et tendances avancées' 
        },
        { 
          svgPath: '<path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path><path d="M13.73 21a2 2 0 0 1-3.46 0"></path>',
          title: 'Alertes', 
          desc: 'Notifications personnalisées' 
        },
        { 
          svgPath: '<path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>',
          title: 'Sécurité', 
          desc: 'Protection de vos données' 
        }
      ]
    };
  },
  methods: {
    formatPrice(price) {
      return price.toLocaleString('en-US', { 
        minimumFractionDigits: 2, 
        maximumFractionDigits: 2 
      });
    }
  }
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400;500;600;700&family=Inter:wght@400;500;600;700&display=swap');

.home-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #000000 100%);
  font-family: 'Inter', sans-serif;
  color: white;
  position: relative;
  overflow: hidden;
}

/* Background blobs */
.background-blobs {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.blob {
  position: absolute;
  width: 384px;
  height: 384px;
  border-radius: 50%;
  filter: blur(64px);
  opacity: 0.1;
  animation: blob 7s infinite;
}

.blob-1 {
  top: 10%;
  left: 20%;
  background: #3b82f6;
}

.blob-2 {
  top: 20%;
  right: 20%;
  background: #a855f7;
  animation-delay: 2s;
}

.blob-3 {
  bottom: 10%;
  left: 50%;
  background: #ec4899;
  animation-delay: 4s;
}

@keyframes blob {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, -50px) scale(1.1); }
  66% { transform: translate(-20px, 20px) scale(0.9); }
}

/* Hero Section */
.hero-section {
  position: relative;
  max-width: 1280px;
  margin: 0 auto;
  padding: 4rem 1.5rem;
  text-align: center;
}

.hero-content {
  animation: fadeInUp 0.8s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(59, 130, 246, 0.1);
  border: 1px solid rgba(59, 130, 246, 0.3);
  border-radius: 2rem;
  padding: 0.5rem 1rem;
  margin-bottom: 1.5rem;
  font-size: 0.875rem;
  color: #60a5fa;
}

.hero-title {
  font-size: clamp(2.5rem, 5vw, 4rem);
  font-weight: 700;
  font-family: 'Space Grotesk', sans-serif;
  letter-spacing: -0.025em;
  margin-bottom: 1.5rem;
  background: linear-gradient(to right, #60a5fa, #a78bfa);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 1.25rem;
  color: #94a3b8;
  max-width: 700px;
  margin: 0 auto 2rem;
  line-height: 1.6;
}

.hero-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
}

.btn-primary {
  background: linear-gradient(to right, #2563eb, #3b82f6);
  color: white;
  padding: 0.875rem 2rem;
  border-radius: 0.5rem;
  border: none;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  transition: all 0.2s;
  font-family: 'Space Grotesk', sans-serif;
}

.btn-primary:hover {
  transform: scale(1.05);
}

.btn-secondary {
  background: rgba(51, 65, 85, 0.5);
  border: 1px solid #475569;
  color: #cbd5e1;
  padding: 0.875rem 2rem;
  border-radius: 0.5rem;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary:hover {
  background: #334155;
  transform: scale(1.05);
}

/* Crypto Section */
.crypto-section {
  max-width: 1280px;
  margin: 0 auto;
  padding: 2rem 1.5rem;
}

.section-title {
  font-size: 2rem;
  font-weight: 700;
  font-family: 'Space Grotesk', sans-serif;
  margin-bottom: 2rem;
  text-align: center;
}

.crypto-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
  margin-bottom: 4rem;
}

.crypto-card {
  background: rgba(30, 41, 59, 0.5);
  backdrop-filter: blur(24px);
  border: 1px solid rgba(71, 85, 105, 0.5);
  border-radius: 1rem;
  padding: 1.5rem;
  animation: fadeInUp 0.6s ease-out both;
  transition: transform 0.3s, box-shadow 0.3s;
}

.crypto-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(59, 130, 246, 0.2);
}

.crypto-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1rem;
}

.crypto-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.crypto-icon {
  width: 3rem;
  height: 3rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
}

.crypto-name {
  font-weight: 600;
  font-size: 1.125rem;
}

.crypto-symbol {
  color: #94a3b8;
  font-size: 0.875rem;
}

.crypto-change {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  padding: 0.25rem 0.75rem;
  border-radius: 1rem;
  font-size: 0.875rem;
  font-weight: 600;
}

.crypto-change.positive {
  background: rgba(34, 197, 94, 0.1);
  color: #86efac;
}

.crypto-change.negative {
  background: rgba(239, 68, 68, 0.1);
  color: #fca5a5;
}

.crypto-price {
  font-size: 2rem;
  font-weight: 700;
  font-family: 'Space Grotesk', sans-serif;
  margin-bottom: 1rem;
}

.crypto-chart {
  height: 60px;
  background: rgba(51, 65, 85, 0.3);
  border-radius: 0.5rem;
  margin-bottom: 1rem;
  display: flex;
  align-items: flex-end;
  padding: 0.5rem;
  gap: 2px;
}

.chart-bar {
  flex: 1;
  border-radius: 2px;
}

.chart-bar.positive-bar {
  background: #22c55e;
}

.chart-bar.negative-bar {
  background: #ef4444;
}

.crypto-details-btn {
  width: 100%;
  background: transparent;
  border: 1px solid;
  padding: 0.75rem;
  border-radius: 0.5rem;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.crypto-details-btn:hover {
  background: rgba(255, 255, 255, 0.05);
}

/* Features Section */
.features-section {
  max-width: 1280px;
  margin: 0 auto;
  padding: 2rem 1.5rem;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
  margin-bottom: 4rem;
}

.feature-card {
  background: rgba(30, 41, 59, 0.5);
  backdrop-filter: blur(24px);
  border: 1px solid rgba(71, 85, 105, 0.5);
  border-radius: 1rem;
  padding: 2rem;
  text-align: center;
  animation: fadeInUp 0.6s ease-out both;
  transition: transform 0.3s, background 0.3s;
}

.feature-card:hover {
  transform: translateY(-4px);
  background: rgba(59, 130, 246, 0.1);
}

.feature-icon {
  width: 4rem;
  height: 4rem;
  margin: 0 auto 1rem;
  background: linear-gradient(135deg, #3b82f6, #8b5cf6);
  border-radius: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.feature-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  font-family: 'Space Grotesk', sans-serif;
}

.feature-desc {
  color: #94a3b8;
  font-size: 0.875rem;
}

/* CTA Section */
.cta-section {
  max-width: 1280px;
  margin: 0 auto;
  padding: 2rem 1.5rem 4rem;
}

.cta-card {
  background: rgba(30, 41, 59, 0.5);
  backdrop-filter: blur(24px);
  border: 1px solid rgba(71, 85, 105, 0.5);
  border-radius: 1rem;
  padding: 3rem 2rem;
  text-align: center;
}

.cta-title {
  font-size: 2rem;
  font-weight: 700;
  font-family: 'Space Grotesk', sans-serif;
  margin-bottom: 1rem;
}

.cta-subtitle {
  color: #94a3b8;
  font-size: 1.125rem;
  margin-bottom: 2rem;
  max-width: 600px;
  margin: 0 auto 2rem;
}

.btn-cta {
  background: linear-gradient(to right, #2563eb, #3b82f6);
  color: white;
  padding: 1rem 3rem;
  border-radius: 0.5rem;
  border: none;
  font-size: 1.125rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  font-family: 'Space Grotesk', sans-serif;
}

.btn-cta:hover {
  transform: scale(1.05);
  box-shadow: 0 10px 30px rgba(59, 130, 246, 0.3);
}

/* Responsive */
@media (max-width: 768px) {
  .hero-section {
    padding: 3rem 1rem;
  }

  .hero-title {
    font-size: 2rem;
  }

  .hero-subtitle {
    font-size: 1rem;
  }

  .crypto-grid,
  .features-grid {
    grid-template-columns: 1fr;
  }

  .cta-card {
    padding: 2rem 1rem;
  }
}
</style>