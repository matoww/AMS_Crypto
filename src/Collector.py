import requests
import os
import urllib3

# Désactiver les warnings SSL (auto-signé)
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

# --- Étape 1 : récupérer les infos CoinCap ---
api_key = os.getenv("API_KEY")
coincap_url = "https://rest.coincap.io/v3/assets"
parameters = {"limit": 20}

response = requests.get(coincap_url, headers={"Authorization": f"Bearer {api_key}"}, params=parameters)

if response.status_code != 200:
    print(f"Erreur CoinCap {response.status_code}: {response.text}")
    exit(1)

crypto_data = response.json()["data"]  # liste de cryptos

# --- Étape 2 : récupérer le JWT depuis ton backend ---
login_url = "https://serveur-api-crypto-service:8080/auth/login"  # adapte si HTTPS
login_payload = {
    "username": os.getenv("ADMIN_MAIL"),
    "password": os.getenv("ADMIN_PASSWORD")
}

login_response = requests.post(login_url, json=login_payload,verify=False)

if login_response.status_code != 200:
    print(f"Erreur login {login_response.status_code}: {login_response.text}")
    exit(1)

jwt_token = login_response.json()["token"]  # selon ton backend, la clé peut être "jwt" ou "accessToken"

# --- Étape 3 : envoyer les données vers ton backend ---
submit_url = "https://serveur-api-crypto-service:8080/addCrypto"  # adapte selon ton endpoint
submit_response = requests.post(submit_url, json=crypto_data, headers={"Authorization": f"Bearer {jwt_token}"}, verify=False)

if submit_response.status_code == 200:
    print("Données envoyées avec succès !")
else:
    print(f"Erreur envoi {submit_response.status_code}: {submit_response.text}")

