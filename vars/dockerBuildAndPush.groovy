def call() {
    pipeline {
        agent any

        environment {
            DOCKERHUB_CREDENTIALS = credentials('dockerhub-creds')
            DOCKERHUB_REPO = "yourdockerusername/yourapp"
        }

        stages {
            stage('Checkout') {
                steps { checkout scm }
            }

            stage('Build & Push') {
                steps {
                    script {
                        def SHA = sh(script: "git rev-parse --short HEAD", returnStdout: true).trim()
                        sh """
                        docker build -t ${DOCKERHUB_REPO}:${SHA} .
                        docker tag ${DOCKERHUB_REPO}:${SHA} ${DOCKERHUB_REPO}:latest
                        echo "${DOCKERHUB_CREDENTIALS_PSW}" | docker login -u "${DOCKERHUB_CREDENTIALS_USR}" --password-stdin
                        docker push ${DOCKERHUB_REPO}:${SHA}
                        docker push ${DOCKERHUB_REPO}:latest
                        """
                    }
                }
            }
        }
    }
}
