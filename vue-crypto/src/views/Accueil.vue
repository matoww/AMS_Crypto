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
          avec nos prévisions
        </p>

        <div class="hero-buttons">
          <a class="btn-primary" href="/register">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
              <polyline points="17 6 23 6 23 12"></polyline>
            </svg>
            Commencer
          </a>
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
              <div 
                class="crypto-icon" 
                :style="{ 
                  background: `color-mix(in srgb, ${crypto.color}, transparent 80%)`, 
                  color: crypto.color,
                  border: `1px solid color-mix(in srgb, ${crypto.color}, transparent 60%)`
                }"
              >
                {{ crypto.icon }}
              </div>
              <div>
                <div class="crypto-name">{{ crypto.name.length < 10 ? crypto.name : crypto.name.split(" ")[0] }}</div>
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
              {{ Math.abs(crypto.change[0]) }}%
            </div>
          </div>

          <div class="crypto-price">
            ${{ formatPrice(crypto.price[0]) }}
          </div>

          <div class="crypto-chart">
            <div 
              v-for="(val, index) in crypto.price" 
              :key="index"
              class="chart-bar"
              :class="val >= crypto.avgPrice ? 'positive-bar' : 'negative-bar'"
              :style="{ 
                /* On part du milieu (50%). 
                  On calcule l'écart en % : (valeur - moyenne) / moyenne.
                  On multiplie par 500 pour amplifier le mouvement visuel.
                */
                height: `${Math.min(50 + ((val - crypto.avgPrice) / crypto.avgPrice) * 2000, 100)}%`,
                opacity: `${0.3 + Math.random() * 0.5}`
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
        <a href="/register" class="btn-cta">Créer un compte gratuitement</a>
      </div>
    </section>
  </div>
</template>

<script>
export default {
  name: 'AccueilView',
  data() {
    return {
      CRYPTO_CONFIG: {
        'BTC': { color: '#f7931a', icon: '₿' },
        'ETH': { color: '#627eea', icon: 'Ξ' },
        'ADA': { color: '#0033ad', icon: '₳' },
        'SOL': { color: '#00d4aa', icon: '◎' },
        'DOT': { color: '#e6007a', icon: '●' },
        'XRP': { color: '#00561b', icon: 'X' }
      },
      cryptoNames: [],
      cryptoData: [],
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
    },


    async getCryptoName() {
      try{
        const response = await fetch('https://localhost:32080/getCryptoNameLimit?limit=9', {
          method: 'GET'
        });
        
        if (response.ok) {
          const cryptoNames = await response.json();
          this.cryptoNames = cryptoNames;
        }
        else {
          this.message = "Erreur lors de la récupération des données crypto.";
        }

      }
      catch(error){
        console.error('Erreur lors de la récupération des données crypto :', error);
      }
    },

    async getCryptoInfo(){
      const namesList = this.cryptoNames
      const params = new URLSearchParams();
      namesList.forEach(name => params.append('names', name));
      try{
        const response = await fetch('https://localhost:32080/getInfoCryptoList?' + params.toString(), {
          method: 'GET'
        });
        
        if (response.ok) {
          const cryptoInfos = await response.json();
          const finalData=[]
          for (let i = 0; i < cryptoInfos.length; i++) {
            const prices = cryptoInfos[i].map(item => item.prixUSD);
            const avgPrice = prices.reduce((a, b) => a + b, 0) / prices.length;
            const config = this.CRYPTO_CONFIG[cryptoInfos[i][0].cryptoMonnaie.symbole] || { 
              color: this.stringToColor(cryptoInfos[i][0].cryptoMonnaie.symbole), 
              icon: cryptoInfos[i][0].cryptoMonnaie.symbole.charAt(0) // On prend la 1ère lettre si pas d'icône
            };

            const formatedData = {
              id: i + 1,
              name: cryptoInfos[i][0].cryptoMonnaie.nom,
              symbol: cryptoInfos[i][0].cryptoMonnaie.symbole,
              price: prices,
              change: cryptoInfos[i].map(item => item.variation),
              avgPrice: avgPrice, 
              icon: config.icon,
              color: config.color
            };

            finalData.push(formatedData);
          }
          this.cryptoData=finalData
        }
        else {
          this.message = "Erreur lors de la récupération des informations crypto.";
        }
      }
      catch(error){
        console.error('Erreur lors de la récupération des informations crypto :', error);
      }
    },

    // Fonction pour générer une couleur fixe à partir d'une chaîne de caractères
    stringToColor(str){
      let hash = 0;
      for (let i = 0; i < str.length; i++) {
        hash = str.charCodeAt(i) + ((hash << 5) - hash);
      }
      
      // H (Teinte) : On utilise le hash pour varier la couleur (0-360)
      const h = Math.abs(hash) % 360;
      // S (Saturation) : On reste entre 70% et 90% pour avoir des couleurs vives
      const s = 80;
      // L (Luminosité) : On bloque entre 65% et 75% pour éviter le trop sombre
      const l = 70;
      
      return `hsl(${h}, ${s}%, ${l}%)`;
    }
  },
  async mounted() {
    await this.getCryptoName();
    if (this.cryptoNames.length > 0) {
      await this.getCryptoInfo();
    }
  }
}
</script>

<style scoped src="@/assets/accueil.css"/>