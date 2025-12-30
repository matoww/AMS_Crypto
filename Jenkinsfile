pipeline {
    agent any

    environment {
        REGISTRY = "docker.io/matow648"
        IMAGE_NAME = "python-coincap"
        IMAGE_TAG = "${BUILD_NUMBER}"
    }

    stages {
        stage('Build & Push Docker Image') {
            steps {
                script {
                    // On utilise le plugin Docker au lieu du shell
                    // 'dockerhub-creds' doit être de type "Username with password"
                    docker.withRegistry('https://index.docker.io/v1/', 'dockerhub-creds') {
                        def appImage = docker.build("${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}")
                        appImage.push()
                    }
                }
            }
        }

        stage('Prepare Deployment') {
            steps {
                // sed est généralement présent de base dans l'image Jenkins (Debian)
                sh "sed -i 's|IMAGE_TAG|${IMAGE_TAG}|g' k8s/deployment.yaml"
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                withKubeConfig([credentialsId: 'kubeconfig']) {
                    // Si kubectl n'est pas trouvé, il faudra l'installer dans le conteneur 
                    // ou utiliser un agent avec kubectl pré-installé
                    sh 'kubectl apply -f k8s/deployment.yaml'
                }
            }
        }
    }
}