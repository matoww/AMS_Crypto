pipeline {
    agent any

    environment {
        REGISTRY = "docker.io/matow648"
        IMAGE_NAME = "vue-crypto"
        IMAGE_TAG = "latest"
    }
    tools {
        nodejs 'NodeJs25' 
    }

    stages {
        stage('Build') {
            steps {
                dir('vue-crypto') {
                    sh 'npm install'
                    sh 'npm run build'
                }
            }
        }

        stage('Docker Build & Push') {
            steps {
                script {
                    sh 'docker build -t $REGISTRY/$IMAGE_NAME:latest .'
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
