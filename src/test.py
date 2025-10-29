import requests

url = "https://rest.coincap.io/v3/assets/bitcoin"
response = requests.get(url)

# Vérifie le code de statut
if response.status_code == 200:
    data = response.json()  # Convertit la réponse JSON en dictionnaire Python
    print(data)
else:
    print(f"Erreur {response.status_code}: {response.text}")
