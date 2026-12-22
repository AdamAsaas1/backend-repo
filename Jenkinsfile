pipeline {
    agent any

    environment {
        IMAGE_NAME = 'adamasaas/backend'
        IMAGE_TAG = "${env.BRANCH_NAME}-${env.GIT_COMMIT}"
    }

    stages {
        // 1. Fabriquer le .jar
        stage('Build Maven') {
            steps {
                dir('maven') {
                    sh 'mvn clean verify'
                }
            }
        }

        // 2. Fabriquer l'image
        stage('Build Docker Image') {
            steps {
                sh "docker build -t $IMAGE_NAME:$IMAGE_TAG ."
            }
        }

        // 3. Se connecter avec le token du coffre-fort
        stage('Login Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh 'echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin'
                }
            }
        }

        // 4. Envoyer l'image
        stage('Push Docker Image') {
            steps {
                script {
                    sh "docker push $IMAGE_NAME:$IMAGE_TAG"
                    if (env.BRANCH_NAME == 'main' || env.BRANCH_NAME == 'release') {
                        sh "docker tag $IMAGE_NAME:$IMAGE_TAG $IMAGE_NAME:latest"
                        sh "docker push $IMAGE_NAME:latest"
                    }
                }
            }
        }
    }

    post {
        always { deleteDir() }
        success {
            echo 'Pipeline reussi !'
            build job: '/infra-deploy/main', wait: false
        }
        failure { echo 'Pipeline echoue !' }
    }
}
