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
        subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - SUCCESS",
        body: """<html>
                  <p>Hola Antony,</p>
                  <p>El build <b>${env.JOB_NAME} #${env.BUILD_NUMBER}</b> fue exitoso.</p>
                  <p>Resumen: ${currentBuild.testResultAction.passCount} passed / ${currentBuild.testResultAction.failCount} failed</p>
                  <p>👉 <a href="${env.BUILD_URL}">Ver detalles en Jenkins</a></p>
                </html>""",
        to: "antony.montalvo.rosales@gmail.com",
        mimeType: 'text/html'
    )
}
failure {
    emailext (
        subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - FAILED",
        body: """<html>
                  <p>Hola Antony,</p>
                  <p>El build <b>${env.JOB_NAME} #${env.BUILD_NUMBER}</b> falló.</p>
                  <p>Resumen: ${currentBuild.testResultAction.passCount} passed / ${currentBuild.testResultAction.failCount} failed</p>
                  <p>👉 <a href="${env.BUILD_URL}">Ver logs en Jenkins</a></p>
                </html>""",
        to: "antony.montalvo.rosales@gmail.com",
        mimeType: 'text/html'
    )
}
    }
}
