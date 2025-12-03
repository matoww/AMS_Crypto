import requests
import os

api_key = os.getenv("API_KEY")
parameters={
    "limit": 20
}
url = "https://rest.coincap.io/v3/assets"
response = requests.get(url, headers={"Authorization": f"Bearer {api_key}"},params=parameters)

if response.status_code == 200:
    data = response.json()
    print(data)
else:
    print(f"Erreur {response.status_code}: {response.text}")
