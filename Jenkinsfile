pipeline {
    agent any
    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: 'https://github.com/antonymontalvorosales/AutoWebAmazon.git'
            }
        }
        stage('Build & Test') {
            steps {
                bat 'mvn clean test'
            }
        }
        stage('Allure Report') {
            steps {
                allure includeProperties: false, jdk: '', results: [[path: 'target/allure-results']]
            }
        }
    }
    post {
        always {
            junit 'target/surefire-reports/*.xml'
        }
        success {
            emailext (
                subject: "✅ Jenkins Build Exitoso - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """Hola Antony,<br><br>
                         El build <b>${env.JOB_NAME} #${env.BUILD_NUMBER}</b> fue exitoso.<br>
                         Revisa los reportes en Jenkins.<br><br>
                         - Jenkins""",
                to: "antony.montalvo.rosales@gmail.com"
            )
        }
        failure {
            emailext (
                subject: "❌ Jenkins Build Fallido - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """Hola Antony,<br><br>
                         El build <b>${env.JOB_NAME} #${env.BUILD_NUMBER}</b> falló.<br>
                         Revisa la consola de Jenkins para más detalles.<br><br>
                         - Jenkins""",
                to: "antony.montalvo.rosales@gmail.com"
            )
        }
    }
}
