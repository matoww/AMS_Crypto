FROM python:3.11
WORKDIR /app

# Copie les dépendances et les installe
COPY requirements.txt .
RUN pip install -r requirements.txt

# Copie le reste du code
COPY src/. .

# Commande de lancement
CMD ["python", "Collector.py"]