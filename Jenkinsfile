pipeline {
    agent any

    environment {
        REGISTRY = "docker.io/matow648"
        IMAGE_NAME = "python-coincap"
        IMAGE_TAG = "${BUILD_NUMBER}"
    }

    stages {
        stage('Unit Tests & Coverage') {
            agent{
                docker {
                    image 'python:3.12-slim'
                    args '-u root'
                }
            }
            steps {
                sh 'pip install pytest pytest-cov requests-mock requests'
                sh 'pytest --cov=src --cov-report=xml:coverage.xml --junitxml=results.xml'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                script{
                    def scannerHome = tool 'SonarScanner'

                    withSonarQubeEnv('SonarQube') {
                        sh "${SCANNER_HOME}/bin/sonar-scanner \
                            -Dsonar.projectKey=Crypto-Collecteur \
                            -Dsonar.sources=src \
                            -Dsonar.python.coverage.reportPaths=coverage.xml"
                    }
                }
            }
        }

        stage('Build & Push Docker Image') {
            steps {
                script {
                    docker.withRegistry('https://index.docker.io/v1/', 'dockerhub-creds') {
                        def appImage = docker.build("${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}")
                        appImage.push()
                    }
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                withKubeConfig([credentialsId: 'kubeconfig']) {
                    sh "sed -i 's|IMAGE_TAG|${IMAGE_TAG}|g' k8s/deployment.yaml" 
                    sh 'kubectl apply -f k8s/deployment.yaml'
                }
            }
        }
    }
}