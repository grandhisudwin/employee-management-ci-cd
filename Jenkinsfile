pipeline {
    agent any

    environment {
        JAVA_HOME = 'C:\\Java\\jdk-25.0.4.1'

        PATH = "C:\\Java\\jdk-25.0.4.1\\bin;C:\\apache-maven-3.9.16\\bin;C:\\Users\\grand\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin;${env.PATH}"

        KUBECONFIG = 'C:\\Users\\grand\\.kube\\config'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out source code'
            }
        }

        stage('Verify Tools') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'docker --version'
                bat 'docker info'
                bat 'kubectl --context docker-desktop version'
                bat 'kubectl --context docker-desktop get nodes'
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts(
                    artifacts: 'target/*.jar',
                    fingerprint: true
                )
            }
        }

        stage('Docker Build') {
            steps {
                bat 'docker build -t employee-management:latest .'
                bat 'docker pull mysql:8.4'
                bat 'docker pull phpmyadmin:5.2'
                bat 'docker images'
            }
        }

        stage('Verify Kubernetes Secret') {
            steps {
                bat 'kubectl --context docker-desktop get secret employee-mysql-secret'
            }
        }

        stage('Deploy MySQL') {
            steps {
                bat 'kubectl --context docker-desktop apply -f k8s/mysql-pvc.yaml'

                bat 'kubectl --context docker-desktop apply -f k8s/mysql-service.yaml'

                bat 'kubectl --context docker-desktop apply -f k8s/mysql-deployment.yaml'

                bat 'kubectl --context docker-desktop rollout status deployment/employee-mysql-deployment --timeout=180s'
            }
        }

        stage('Deploy Spring Boot') {
            steps {
                bat 'kubectl --context docker-desktop apply -f k8s/deployment.yaml'

                bat 'kubectl --context docker-desktop apply -f k8s/service.yaml'

                bat 'kubectl --context docker-desktop rollout restart deployment/employee-deployment'

                bat 'kubectl --context docker-desktop rollout status deployment/employee-deployment --timeout=180s'
            }
        }

        stage('Deploy phpMyAdmin') {
            steps {
                bat 'kubectl --context docker-desktop apply -f k8s/phpmyadmin-deployment.yaml'

                bat 'kubectl --context docker-desktop apply -f k8s/phpmyadmin-service.yaml'

                bat 'kubectl --context docker-desktop rollout restart deployment/employee-phpmyadmin-deployment'

                bat 'kubectl --context docker-desktop rollout status deployment/employee-phpmyadmin-deployment --timeout=180s'
            }
        }

        stage('Verify Deployment') {
            steps {
                bat 'kubectl --context docker-desktop get deployments'
                bat 'kubectl --context docker-desktop get pods'
                bat 'kubectl --context docker-desktop get services'
                bat 'kubectl --context docker-desktop get pvc'

                bat 'curl.exe --fail --silent --show-error --output NUL http://localhost:30081/login.html'

                bat 'curl.exe --fail --silent --show-error --output NUL http://localhost:30082/'
            }
        }
    }

    post {
        success {
            echo 'All three components successfully deployed to Kubernetes!'
            echo 'Spring Boot: http://localhost:30081/login.html'
            echo 'phpMyAdmin: http://localhost:30082/'
            echo 'MySQL database is running with persistent storage.'
        }

        failure {
            echo 'Pipeline failed. Check console output.'
        }
    }
}