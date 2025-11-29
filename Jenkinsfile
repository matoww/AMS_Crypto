pipeline {
    agent any

    environment {
        IMAGE_NAME = "matow648/vue-crypto"
        IMAGE_TAG = "latest"
    }

    stages {
        stage('Build') {
            steps {
                sh 'npm install'
                sh 'npm run build'
            }
        }

        stage('Docker Build & Push') {
            steps {
                script {
                    docker.build("${IMAGE_NAME}:${IMAGE_TAG}").push()
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                sh 'kubectl apply -f vue-frontend-deployment.yaml'
            }
        }
    }
}
