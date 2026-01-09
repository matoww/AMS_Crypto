import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  insecureSkipTLSVerify: true,
  stages: [
    { duration: '30s', target: 50 },  // Montée à 50 utilisateurs simultanés
    { duration: '1m', target: 100 },  // Pic de charge à 100 utilisateurs
    { duration: '30s', target: 0 },    // Redescente
  ],
  thresholds: {
    'http_req_duration': ['p(95)<400'], // 95% des requêtes sous 400ms
    'http_req_failed': ['rate<0.01'],   // Moins de 1% d'erreurs
  },
};

// Configuration de l'URL de base (NodePort Kubernetes exposé sur l'hôte)
const BASE_URL = 'https://host.docker.internal:32080';

export default function () {
  // --- 1. TEST DE CONNEXION (Point d'accès critique) ---
  const loginPayload = JSON.stringify({
    email: 'a@gmail.com',
    motDePasse: '123'
  });
  
  const loginRes = http.post(`${BASE_URL}/auth/login`, loginPayload, {
    headers: { 'Content-Type': 'application/json' },
  });

  check(loginRes, {
    'login success (200)': (r) => r.status === 200,
    'has token': (r) => r.json().token !== undefined,
  });

  const token = loginRes.json().token;
  const authParams = {
    headers: { 'Authorization': `Bearer ${token}` },
  };

  // --- 2. TEST DE RÉCUPÉRATION DE DONNÉES (Lecture intensive) ---
  const infoRes = http.get(`${BASE_URL}/getInfoCrypto/Bitcoin?limit=10`, authParams);
  
  check(infoRes, {
    'get info success (200)': (r) => r.status === 200,
    'data returned': (r) => r.json().length > 0,
  });

  // --- 3. TEST DE PRÉVISION (Calcul intensif) ---
  const predRes = http.get(`${BASE_URL}/getPrediction/Bitcoin?horizon=6`, authParams);
  
  check(predRes, {
    'prediction success (200)': (r) => r.status === 200,
    'has predicted price': (r) => r.json().combinedPrediction !== undefined,
  });

  sleep(1); // Temps de pause entre deux cycles utilisateurs
}