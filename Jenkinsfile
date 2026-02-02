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
                subject: "✅ Build Exitoso - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """<html>
                          <p>Hola Antony,</p>
                          <p>El build <b>${env.JOB_NAME} #${env.BUILD_NUMBER}</b> fue exitoso.</p>
                          <p><b>Resumen de pruebas:</b></p>
                          <ul>
                            <li>Total: ${currentBuild.testResultAction.totalCount}</li>
                            <li>Pasadas: ${currentBuild.testResultAction.passCount}</li>
                            <li>Fallidas: ${currentBuild.testResultAction.failCount}</li>
                            <li>Saltadas: ${currentBuild.testResultAction.skipCount}</li>
                          </ul>
                          <p><b>Detalles del build:</b></p>
                          <ul>
                            <li>Duración: ${currentBuild.durationString}</li>
                            <li>Resultado: ${currentBuild.currentResult}</li>
                          </ul>
                          <p>👉 <a href="${env.BUILD_URL}">Ver consola y reportes en Jenkins</a></p>
                          <p>👉 <a href="${env.BUILD_URL}allure">Ver reporte Allure</a></p>
                          <br>
                          <p>- Jenkins</p>
                        </html>""",
                to: "antony.montalvo.rosales@gmail.com",
                mimeType: 'text/html'
            )
        }
        failure {
            emailext (
                subject: "❌ Build Fallido - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """<html>
                          <p>Hola Antony,</p>
                          <p>El build <b>${env.JOB_NAME} #${env.BUILD_NUMBER}</b> falló.</p>
                          <p><b>Resumen de pruebas:</b></p>
                          <ul>
                            <li>Total: ${currentBuild.testResultAction.totalCount}</li>
                            <li>Pasadas: ${currentBuild.testResultAction.passCount}</li>
                            <li>Fallidas: ${currentBuild.testResultAction.failCount}</li>
                            <li>Saltadas: ${currentBuild.testResultAction.skipCount}</li>
                          </ul>
                          <p>👉 <a href="${env.BUILD_URL}">Ver consola y logs en Jenkins</a></p>
                          <br>
                          <p>- Jenkins</p>
                        </html>""",
                to: "antony.montalvo.rosales@gmail.com",
                mimeType: 'text/html'
            )
        }
    }
}
