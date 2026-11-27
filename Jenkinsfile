pipeline {
    agent any

    tools {
        jdk 'java_home'
        maven 'Maven-3.9.16'
    }

    environment {
        // Change to your Docker Hub username
        DOCKER_IMAGE = 'rishitha2006/student-placement'
        K8S_NAMESPACE = 'placement'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B clean package -DskipTests'
                    } else {
                        bat 'mvn -B clean package -DskipTests'
                    }
                }
            }
        }

        stage('Test') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B test'
                    } else {
                        bat 'mvn -B test'
                    }
                }
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                script {
                    if (isUnix()) {
                        sh "docker build -t ${DOCKER_IMAGE}:${BUILD_NUMBER} -t ${DOCKER_IMAGE}:latest ."
                    } else {
                        bat "docker build -t ${DOCKER_IMAGE}:${BUILD_NUMBER} -t ${DOCKER_IMAGE}:latest ."
                    }
                }
            }
        }

        stage('Docker Push') {
            steps {
                script {
                    def hasCreds = false
                    try {
                        withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                            hasCreds = true
                            if (isUnix()) {
                                sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                                sh "docker push ${DOCKER_IMAGE}:${BUILD_NUMBER}"
                                sh "docker push ${DOCKER_IMAGE}:latest"
                                sh 'docker logout'
                            } else {
                                bat 'echo %DOCKER_PASS% | docker login -u %DOCKER_USER% --password-stdin'
                                bat "docker push ${DOCKER_IMAGE}:${BUILD_NUMBER}"
                                bat "docker push ${DOCKER_IMAGE}:latest"
                                bat 'docker logout'
                            }
                        }
                    } catch (Exception e) {
                        echo "[INFO] DockerHub credentials ('dockerhub-creds') not configured in Jenkins. Skipping push stage."
                    }
                }
            }
        }

        stage('Kubernetes Deploy') {
            steps {
                script {
                    try {
                        if (isUnix()) {
                            sh 'kubectl cluster-info --request-timeout=5s'
                            sh 'kubectl apply -f k8s/namespace.yaml'
                            sh 'kubectl apply -n "$K8S_NAMESPACE" -f k8s/app-service.yaml'
                            sh "sed \"s|IMAGE_PLACEHOLDER|${DOCKER_IMAGE}:${BUILD_NUMBER}|g\" k8s/app-deployment.yaml | kubectl apply -n \"$K8S_NAMESPACE\" -f -"
                            sh 'kubectl rollout status deployment/student-placement -n "$K8S_NAMESPACE" --timeout=60s'
                        } else {
                            bat 'kubectl cluster-info --request-timeout=5s'
                            bat 'kubectl apply -f k8s/namespace.yaml'
                            bat 'kubectl apply -n "%K8S_NAMESPACE%" -f k8s/app-service.yaml'
                            powershell """
                                (Get-Content k8s/app-deployment.yaml) -replace 'IMAGE_PLACEHOLDER', '${DOCKER_IMAGE}:${BUILD_NUMBER}' | kubectl apply -n '${K8S_NAMESPACE}' -f -
                            """
                            bat 'kubectl rollout status deployment/student-placement -n "%K8S_NAMESPACE%" --timeout=60s'
                        }
                    } catch (Exception e) {
                        echo "[INFO] Kubernetes cluster not reachable or not running. Skipping deployment stage."
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'CI/CD pipeline completed successfully.'
        }
        failure {
            echo 'Pipeline failed. Please review stage logs.'
        }
    }
}
