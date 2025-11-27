pipeline {
    agent any

    environment {
        REGISTRY = "docker.io/matow648"
        IMAGE_NAME = "serveur-api-crypto"          
    }

    

    stages {

        stage('Run Unit Tests') {
            dir('serveur') {
                steps {
                    withMaven(maven: 'M3') {
                        sh 'mvn clean test' 
                    }
                }
            }
        }

        stage('Build Docker Image') {
            dir('serveur') {
                steps {
                    sh 'docker build -t $REGISTRY/$IMAGE_NAME:latest .'
                }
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