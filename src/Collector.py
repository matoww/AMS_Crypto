import requests
import os
import urllib3

# Désactiver les warnings SSL (auto-signé)
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

# --- Étape 1 : récupérer les infos CoinCap ---
print("API key : ",os.getenv("API_KEY"))
api_key = os.getenv("API_KEY")
coincap_url = "https://rest.coincap.io/v3/assets"
parameters = {"limit": 20}

response = requests.get(coincap_url, headers={"Authorization": f"Bearer {api_key}"}, params=parameters)

if response.status_code != 200:
    print(f"Erreur CoinCap {response.status_code}: {response.text}")
    exit(1)

crypto_data = response.json()["data"]  # liste de cryptos

# --- Étape 2 : récupérer le JWT depuis ton backend ---
login_url = "https://serveur-api-crypto-service:8080/auth/login"
login_payload = {
    "email": os.getenv("MAIL_ADMIN"),
    "motDePasse": os.getenv("ADMIN_PASSWORD")
}

login_response = requests.post(login_url, json=login_payload,verify=False)

if login_response.status_code != 200:
    print(f"Erreur login {login_response.status_code}: {login_response.text}")
    exit(1)

jwt_token = login_response.json()["token"]  

# --- Étape 3 : envoyer les données vers ton backend ---
crypto_payloads = []

for crypto in crypto_data:
    payload = {
        "name": crypto.get("name"),
        "symbol": crypto.get("symbol"),
        "priceUSD": float(crypto.get("priceUsd", 0)),
        "stock": float(crypto.get("supply", 0)),
        "volumeEchange": float(crypto.get("volumeUsd24Hr", 0)),
        "variation": float(crypto.get("changePercent24Hr", 0)),
        "stable": 0.0  # CoinCap ne donne pas ce champ, tu peux le remplir manuellement
    }
    crypto_payloads.append(payload)

submit_url = "https://serveur-api-crypto-service:8080/addCrypto"

for crypto in crypto_payloads:
    response = requests.post(
        submit_url,
        params=crypto,           # <- en QueryString pour @RequestParam
        headers={"Authorization": f"Bearer {jwt_token}"},
        verify=False
    )
    if response.status_code == 200:
        print(f"{crypto['name']} envoyé avec succès !")
    else:
        print(f"Erreur pour {crypto['name']}: {response.status_code}")

