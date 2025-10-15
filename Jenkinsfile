pipeline {
  agent any
  environment {
    IMAGE_NAME = "jenkins-ec2-hostname:${env.BUILD_ID}"
    CONTAINER_NAME = "jenkins-ec2-hostname-app"
  }
  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Build jar (inside Maven container)') {
      steps {
        script {
          docker.image('maven:3.8.6-openjdk-17').inside {
            sh 'mvn -B clean package -DskipTests'
          }
        }
      }
    }

    stage('Build Docker image') {
      steps {
        script {
          // Build Docker image on the host Docker daemon (docker.sock must be mounted)
          sh "docker build -t ${IMAGE_NAME} ."
        }
      }
    }

    stage('Stop & remove old container') {
      steps {
        script {
          sh """
            if [ \$(docker ps -q -f name=${CONTAINER_NAME} | wc -l) -gt 0 ]; then
              docker stop ${CONTAINER_NAME} || true
            fi
            if [ \$(docker ps -aq -f status=exited -f name=${CONTAINER_NAME} | wc -l) -gt 0 ]; then
              docker rm ${CONTAINER_NAME} || true
            fi
          """
        }
      }
    }

    stage('Run new container') {
      steps {
        script {
          sh "docker run -d --name ${CONTAINER_NAME} -p 8081:8081 ${IMAGE_NAME}"
        }
      }
    }

    stage('Health check') {
      steps {
        script {
          sh 'sleep 2' // give container a sec
          sh 'curl -fsS http://localhost:8081/hostname || (echo "Health check failed" && exit 1)'
        }
      }
    }
  }

  post {
    success {
      echo "Deployment successful: container running and /hostname reachable."
    }
    failure {
      echo "Build or deploy failed."
    }
  }
}
