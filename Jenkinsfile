pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
        jdk   'JDK-17'
    }

    environment {
        APP_NAME    = 'employee-service'
        IMAGE_NAME  = "invex/${APP_NAME}"
        IMAGE_TAG   = "${env.BUILD_NUMBER}"
        DOCKER_REGISTRY = 'registry.invex.com'
    }

    stages {

        stage('Checkout') {
            steps {
                echo '==> Checking out source code...'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo '==> Building project...'
                sh 'mvn clean compile -B'
            }
        }

        stage('Unit Tests') {
            steps {
                echo '==> Running unit tests...'
                sh 'mvn test -B'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                    jacoco(
                        execPattern: '**/target/jacoco.exec',
                        classPattern: '**/target/classes',
                        sourcePattern: '**/src/main/java'
                    )
                }
            }
        }

        stage('Package') {
            steps {
                echo '==> Packaging application...'
                sh 'mvn package -DskipTests -B'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                echo '==> Building Docker image...'
                sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} -t ${IMAGE_NAME}:latest ."
            }
        }

        stage('Docker Push') {
            when {
                branch 'main'
            }
            steps {
                echo '==> Pushing image to registry...'
                withCredentials([usernamePassword(
                    credentialsId: 'docker-registry-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh """
                        echo \$DOCKER_PASS | docker login ${DOCKER_REGISTRY} -u \$DOCKER_USER --password-stdin
                        docker push ${IMAGE_NAME}:${IMAGE_TAG}
                        docker push ${IMAGE_NAME}:latest
                    """
                }
            }
        }

        stage('Deploy (Dev)') {
            when {
                branch 'develop'
            }
            steps {
                echo '==> Deploying to Dev environment...'
                sh "docker-compose up -d --build"
            }
        }
    }

    post {
        success {
            echo "Pipeline completed successfully for build #${env.BUILD_NUMBER}"
        }
        failure {
            echo "Pipeline FAILED for build #${env.BUILD_NUMBER}"
            // emailext(subject: "Build Failed: ${env.JOB_NAME} #${env.BUILD_NUMBER}", ...)
        }
        always {
            sh 'docker system prune -f || true'
            cleanWs()
        }
    }
}
