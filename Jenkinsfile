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
                    // On récupère le secret 'snyk-token' enregistré à l'étape 2
                    withCredentials([string(credentialsId: 'snyk-token', variable: 'SNYK_TOKEN')]) {
                        // On lance Snyk via Docker. Il va scanner le pom.xml dans le dossier courant.
                        sh 'docker run --rm -v $(pwd):/app -w /app -e SNYK_TOKEN=${SNYK_TOKEN} snyk/snyk:maven snyk test'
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
                script {
                    // 1. On attend que Kubernetes ait fini de démarrer les nouveaux Pods
                    echo "Waiting for pods to be ready..."
                    sh "kubectl rollout status deployment/serveur-api-crypto-deployment --timeout=90s"
                    
                    // 2. On lance k6 en utilisant l'image Docker officielle
                    // On monte le dossier local 'tests' dans le conteneur k6
                    sh """
                    docker run --rm -i \
                        -v ${WORKSPACE}/tests:/tests \
                        grafana/k6 run /tests/performance-test.js
                    """
                }
            }
        }

        stage('Dynamic Security Test (ZAP)') {
            steps {
                script {
                    // Utilisation de l'image Docker officielle de ZAP
                    sh 'docker run --rm -t ghcr.io/zaproxy/zaproxy:stable zap-baseline.py -t http://host.docker.internal:32080 -r report.html'
                }
            }
            post {
                always {
                    // On archive le rapport pour pouvoir le consulter dans Jenkins
                    archiveArtifacts artifacts: 'report.html', fingerprint: true
                }
            }
        }
    }
}