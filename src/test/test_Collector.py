import pytest
from unittest.mock import patch, MagicMock
from src.Collector import get_coincap_data, get_backend_jwt, submit_to_backend

@patch('requests.get')
def test_get_coincap_data_success(mock_get):
    # Simulation d'une réponse réussie
    mock_get.return_value.status_code = 200
    mock_get.return_value.json.return_value = {"data": [{"name": "Bitcoin", "symbol": "BTC"}]}
    
    data = get_coincap_data()
    
    assert len(data) == 1
    assert data[0]["name"] == "Bitcoin"
    mock_get.assert_called_once()

@patch('requests.post')
def test_get_backend_jwt_success(mock_post):
    mock_post.return_value.status_code = 200
    mock_post.return_value.json.return_value = {"token": "fake-jwt-token"}
    
    token = get_backend_jwt()
    
    assert token == "fake-jwt-token"
    mock_post.assert_called_once()

@patch('requests.post')
def test_submit_to_backend_success(mock_post):
    # Configuration du mock pour simuler une réponse 200 OK du backend
    mock_post.return_value.status_code = 200
    
    # Données simulées (format CoinCap)
    fake_jwt = "header.payload.signature"
    fake_crypto_data = [
        {
            "name": "Bitcoin",
            "symbol": "BTC",
            "priceUsd": "50000.00",
            "supply": "19000000",
            "volumeUsd24Hr": "1000000000",
            "changePercent24Hr": "2.5"
        }
    ]
    
    # Exécution de la fonction
    results = submit_to_backend(fake_jwt, fake_crypto_data)
    
    # Vérifications
    assert len(results) == 1
    assert results[0] == ("Bitcoin", 200)
    
    # Vérification des arguments de l'appel POST
    args, kwargs = mock_post.call_args
    assert kwargs['headers']['Authorization'] == f"Bearer {fake_jwt}"
    assert kwargs['verify'] is False
    # Vérification que les paramètres envoyés sont convertis en float
    assert kwargs['params']['priceUSD'] == 50000.0