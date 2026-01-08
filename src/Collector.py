import requests
import os
import urllib3

urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

def get_coincap_data(limit=20):
    api_key = os.getenv("API_KEY")
    url = "https://rest.coincap.io/v3/assets"
    headers = {"Authorization": f"Bearer {api_key}"}
    response = requests.get(url, headers=headers, params={"limit": limit})
    response.raise_for_status()
    return response.json()["data"]

def get_backend_jwt():
    url = "https://serveur-api-crypto-service:8080/auth/login"
    payload = {
        "email": os.getenv("MAIL_ADMIN"),
        "motDePasse": os.getenv("ADMIN_PASSWORD")
    }
    # verify=False car certificat auto-signé mentionné
    response = requests.post(url, json=payload, verify=False)
    response.raise_for_status()
    return response.json()["token"]

def submit_to_backend(jwt_token, crypto_data):
    url = "https://serveur-api-crypto-service:8080/addCrypto"
    headers = {"Authorization": f"Bearer {jwt_token}"}
    
    results = []
    for crypto in crypto_data:
        payload = {
            "name": crypto.get("name"),
            "symbol": crypto.get("symbol"),
            "priceUSD": float(crypto.get("priceUsd", 0)),
            "stock": float(crypto.get("supply", 0)),
            "volumeEchange": float(crypto.get("volumeUsd24Hr", 0)),
            "variation": float(crypto.get("changePercent24Hr", 0)),
            "stable": 0.0
        }
        resp = requests.post(url, params=payload, headers=headers, verify=False)
        results.append((crypto.get("name"), resp.status_code))
    return results

if __name__ == "__main__":
    try:
        data = get_coincap_data()
        token = get_backend_jwt()
        status = submit_to_backend(token, data)
        for name, code in status:
            print(f"{name}: {code}")
    except Exception as e:
        print(f"Erreur critique: {e}")
        exit(1)