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
                bat 'mvn package'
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
            }
        }

        stage('Kubernetes Deploy') {
            steps {
                bat 'kubectl --context docker-desktop apply -f k8s/pvc.yaml'
                bat 'kubectl --context docker-desktop apply -f k8s/deployment.yaml'
                bat 'kubectl --context docker-desktop apply -f k8s/service.yaml'
                bat 'kubectl --context docker-desktop rollout restart deployment/employee-deployment'
            }
        }

        stage('Verify Deployment') {
            steps {
                bat 'kubectl --context docker-desktop rollout status deployment/employee-deployment --timeout=180s'
                bat 'kubectl --context docker-desktop get deployments'
                bat 'kubectl --context docker-desktop get pods'
                bat 'kubectl --context docker-desktop get services'
                bat 'kubectl --context docker-desktop get pvc'
            }
        }
    }

    post {
        success {
            echo 'Application successfully deployed to Kubernetes!'
        }

        failure {
            echo 'Pipeline failed. Check console output.'
        }
    }
}