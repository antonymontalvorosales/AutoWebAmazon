pipeline {
    agent any

    tools {
        maven 'Maven' 
        jdk 'Java17'
        allure 'allure-tool'
    }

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
                script {
                    allure includeProperties: false, jdk: '', results: [[path: 'target/allure-results']]
                }
            }
        }
    }

    post {
        always {
            junit testResults: '**/target/surefire-reports/*.xml', allowEmptyResults: true
        }
        
        success {
            emailext (
                subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - SUCCESS",
                to: "antony.montalvo.rosales@gmail.com",
                mimeType: 'text/html',
                body: """<!DOCTYPE html>
                        <html>
                            <head>
                                <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
                            </head>
                            <body style="font-family: Arial, sans-serif; color: #333;">
                                <div style="background-color: #28a745; color: white; padding: 15px;">
                                    <h2 style="margin: 0;">Build #${env.BUILD_NUMBER} Exitoso</h2>
                                </div>
                                <p>Hola Antony, la automatizacion de Amazon ha finalizado correctamente.</p>
                                <p><b>Resumen de Ejecucion:</b></p>
                                <ul>
                                    <li>Total: \${TEST_COUNTS,var="total"}</li>
                                    <li>Pasados: \${TEST_COUNTS,var="pass"}</li>
                                    <li>Fallados: \${TEST_COUNTS,var="fail"}</li>
                                </ul>
                                <hr>
                                <p>Reporte Allure: <a href="${env.BUILD_URL}allure/">Ver Detalles</a></p>
                            </body>
                        </html>"""
            )
        }

        failure {
            emailext (
                subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - FAILED",
                to: "antony.montalvo.rosales@gmail.com",
                mimeType: 'text/html',
                body: """<!DOCTYPE html>
                        <html>
                            <head>
                                <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
                            </head>
                            <body style="font-family: Arial, sans-serif; color: #333;">
                                <div style="background-color: #dc3545; color: white; padding: 15px;">
                                    <h2 style="margin: 0;">Build #${env.BUILD_NUMBER} Fallido</h2>
                                </div>
                                <p>Se detectaron errores en los tests.</p>
                                <p>Fallados: \${TEST_COUNTS,var="fail"}</p>
                                <p>Reporte: <a href="${env.BUILD_URL}allure/">Ver Evidencia</a></p>
                            </body>
                        </html>"""
            )
        }
    }
}
