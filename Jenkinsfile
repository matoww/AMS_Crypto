pipeline {
    agent any

    environment {
        REGISTRY = "docker.io/matow648"
        IMAGE_NAME = "serveur-api-crypto"
        IMAGE_TAG = "${BUILD_NUMBER}"
        TESTCONTAINERS_RYUK_DISABLED = 'true'          
    }
    tools {
        jdk 'Java21'
        maven 'M3'
    }

    

    stages {

        stage('Run Unit Tests') {
            steps {
                dir('serveur') {
                    withMaven(maven: 'M3'){
                        // JaCoCo générera le rapport ici pendant les tests
                        sh 'mvn test'
                    }
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                dir('serveur') {
                    // "SonarQube" doit correspondre au nom configuré dans Jenkins
                    withSonarQubeEnv('SonarQube') {
                        withMaven(maven: 'M3') {
                            sh "mvn sonar:sonar \
                                -Dsonar.projectKey=Crypto-serveur \
                                -Dsonar.projectName='Crypto-serveur' \
                                -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml"
                        }
                    }
                }
            }
        }

        stage("Quality Gate") {
            steps {
                // Optionnel : met le pipeline en pause en attendant le verdict de SonarQube
                timeout(time: 1, unit: 'HOURS') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Snyk Security Scan') {
            steps {
                dir('serveur') {
                    withCredentials([string(credentialsId: 'snyk-token', variable: 'SNYK_TOKEN')]) {
                        sh '''
                            # 1. Télécharger le binaire Snyk (plus fiable que Docker ici)
                            curl -Lo snyk https://static.snyk.io/cli/latest/snyk-linux
                            chmod +x snyk
                            
                            # 2. Exécuter le test avec le token
                            ./snyk test --token=$SNYK_TOKEN
                        '''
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
        
        stage('Performance & Scalability (k6)') {
            steps {
                withKubeConfig([credentialsId: 'kubeconfig']) {
                    script {
                        echo "Waiting for pods to be ready..."
                        sh "kubectl rollout status deployment/serveur-api-crypto-deployment --timeout=90s"
                    }
                }
                sh "cat test/test-performances.js | docker run --rm -i grafana/k6 run -"
            }
        }

        stage('Dynamic Security Test (ZAP)') {
            steps {
                script {
                    // On monte le dossier courant dans /zap/wrk
                    // On utilise $(pwd) pour récupérer le chemin actuel sous Linux/Jenkins
                    sh 'docker run --rm -v $(pwd):/zap/wrk:rw -t ghcr.io/zaproxy/zaproxy:stable zap-baseline.py -t https://host.docker.internal:32080 -r report.html'
                }
            }
            post {
                always {
                    // Maintenant le fichier existe sur l'hôte, Jenkins peut l'archiver
                    archiveArtifacts artifacts: 'report.html', fingerprint: true
                }
            }
        }
    }
}