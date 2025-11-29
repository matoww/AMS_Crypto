pipeline {
    agent any

    environment {
        REGISTRY = "docker.io/matow648"
        IMAGE_NAME = "serveur-api-crypto"
        TESTCONTAINERS_RYUK_DISABLED = 'true'          
    }

    

    stages {

        stage('Run Unit Tests') {
            steps {
                dir('serveur') {
                    withMaven(maven: 'M3'){
                        sh 'mvn test'
                    }
                }
            }
        }
        stage('Build JAR') {
            steps {
                dir('serveur') {
                    withMaven(maven: 'M3') {
                        // Génération du JAR Spring Boot
                        sh 'mvn clean package -DskipTests'
                    }
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t $REGISTRY/$IMAGE_NAME:latest .'
            }
        }

        stage('Push Image to Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'USER', passwordVariable: 'PASS')]) {
                    sh 'echo $PASS | docker login -u $USER --password-stdin'
                    sh 'docker push $REGISTRY/$IMAGE_NAME:latest'
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                withKubeConfig([credentialsId: 'kubeconfig']) {
                    sh 'kubectl apply -f k8s/deployment.yaml'
                }
            }
        }
    }
}