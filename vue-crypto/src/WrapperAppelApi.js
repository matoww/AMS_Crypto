// src/api.js
import { store } from "@/store.js";

async function apiFetch(url, options = {}) {
    // 1. Ajouter le token d'accès aux headers
    options.headers = {
        ...options.headers,
        'Authorization': `Bearer ${store.token}`,
        'Content-Type': 'application/json'
    };

    let response = await fetch(url, options);

    // 2. Si erreur 401 (Expire), tenter le refresh
    if (response.status === 401 && store.refreshToken) {
        const refreshResponse = await fetch('https://localhost:32080/auth/refresh', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refreshToken: store.refreshToken })
        });

        if (refreshResponse.ok) {
            console.log("ok token")
            const data = await refreshResponse.json();
            // Mettre à jour le store avec le nouveau accessToken
            store.setInfo(store.role, data.accessToken, data.refreshToken, store.userName);
            
            // 3. Rejouer la requête initiale avec le nouveau token
            options.headers['Authorization'] = `Bearer ${data.accessToken}`;
            return fetch(url, options);
        } else {
            // Si le refresh token est aussi expiré -> Déconnexion
            store.clear();
            console.log("mort token")
            //window.location.href = '/login';
        }
    }

    return response;
}

export default apiFetch;