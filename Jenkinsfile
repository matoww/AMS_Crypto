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
                                -Dsonar.projectKey=serveur-api-crypto \
                                -Dsonar.projectName='Serveur API Crypto' \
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
    }
}