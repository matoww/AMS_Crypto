pipeline {
    agent any

    environment {
        REGISTRY = "docker.io/matow648"
        IMAGE_NAME = "vue-crypto"
        IMAGE_TAG = "${BUILD_NUMBER}"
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

        stage('SonarQube Analysis') {
            steps {
                script {
                    // On récupère le chemin du scanner configuré dans Jenkins
                    def scannerHome = tool 'SonarScanner'
                    
                    dir('vue-crypto') {
                        withSonarQubeEnv('SonarQube') {
                            sh "${scannerHome}/bin/sonar-scanner \
                                -Dsonar.projectKey=Crypto-Front \
                                -Dsonar.projectName='Crypto-Front' \
                                -Dsonar.sources=src \
                                -Dsonar.language=js \
                                -Dsonar.exclusions='node_modules/**, dist/**, public/**, *.json, *.config.js'"
                        }
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t $REGISTRY/$IMAGE_NAME:$IMAGE_TAG .'
            }
        }

        stage('Push Image to Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'USER', passwordVariable: 'PASS')]) {
                    sh 'echo $PASS | docker login -u $USER --password-stdin'
                    sh 'docker push $REGISTRY/$IMAGE_NAME:$IMAGE_TAG'
                }
            }
        }

        stage('Prepare Deployment') {
            steps {
                script {
                    sh """
                    sed -i "s|IMAGE_TAG|${IMAGE_TAG}|g" k8s/deployment.yaml
                    """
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

        stage('Dynamic Security Test (ZAP) - Frontend') {
            steps {
                script {
                    // On récupère l'UID et le GID de l'utilisateur Jenkins actuel
                    def userId = sh(script: "id -u", returnStdout: true).trim()
                    def groupId = sh(script: "id -g", returnStdout: true).trim()

                    sh """
                        docker run --rm \
                        -u ${userId}:${groupId} \
                        -v \$(pwd):/zap/wrk:rw \
                        -t ghcr.io/zaproxy/zaproxy:stable \
                        zap-baseline.py -t http://host.docker.internal:30080 \
                        -r report.html || true
                    """
                }
            }
            post {
                always {
                    // Le fichier est maintenant à la racine et appartient à Jenkins
                    archiveArtifacts artifacts: 'report.html', fingerprint: true
                }
            }
        }
    }
}