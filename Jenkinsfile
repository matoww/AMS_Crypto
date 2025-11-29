pipeline {
    agent any

    environment {
        REGISTRY = "docker.io/matow648"
        IMAGE_NAME = "serveur-api-crypto"          
    }

    

    stages {

        stage('Run Unit Tests') {
            steps {
                //utilisation d'un docker pour les tests afin de s'assurer de la bonne connexion à la BDD de test
                script {
                    docker.image('maven:3-openjdk-17').withRun('-v /var/run/docker.sock:/var/run/docker.sock') {
                        dir('serveur') {
                            withMaven(maven: 'M3') {
                                sh 'mvn clean test' 
                            }
                        }
                    }
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                dir('serveur') {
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