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
                charset: 'UTF-8',
                body: """<html>
                            <body style="font-family: Arial, sans-serif; color: #333; line-height: 1.6;">
                                <div style="background-color: #28a745; color: white; padding: 15px; border-radius: 5px;">
                                    <h2 style="margin: 0;">Build #${env.BUILD_NUMBER} Exitoso</h2>
                                </div>
                                <p style="margin-top: 20px;">Hola Antony, la automatizacion de <b>Amazon</b> ha finalizado correctamente.</p>
                                <p><b>Resumen de Ejecucion:</b></p>
                                <ul style="list-style: none; padding-left: 0;">
                                    <li>✅ <b>Total de Tests:</b> \${TEST_COUNTS,var="total"}</li>
                                    <li>✅ <b>Pasados:</b> \${TEST_COUNTS,var="pass"}</li>
                                    <li>❌ <b>Fallados:</b> \${TEST_COUNTS,var="fail"}</li>
                                </ul>
                                <hr style="border: 0; border-top: 1px solid #eee; margin: 20px 0;">
                                <p>📊 <b>Reporte Visual:</b> <a href="${env.BUILD_URL}allure/" style="color: #007bff; text-decoration: none; font-weight: bold;">Ver Allure Report Interactivo</a></p>
                                <p>🔗 <b>Consola Jenkins:</b> <a href="${env.BUILD_URL}" style="color: #007bff; text-decoration: none;">Abrir detalles del Build</a></p>
                            </body>
                         </html>"""
            )
        }

        failure {
            emailext (
                subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - FAILED",
                to: "antony.montalvo.rosales@gmail.com",
                mimeType: 'text/html',
                charset: 'UTF-8',
                body: """<html>
                            <body style="font-family: Arial, sans-serif; color: #333; line-height: 1.6;">
                                <div style="background-color: #dc3545; color: white; padding: 15px; border-radius: 5px;">
                                    <h2 style="margin: 0;">Build #${env.BUILD_NUMBER} Fallido</h2>
                                </div>
                                <p style="margin-top: 20px;">Se detectaron errores en los tests de Amazon.</p>
                                <p><b>Resumen de Errores:</b></p>
                                <ul style="list-style: none; padding-left: 0;">
                                    <li>❌ <b>Tests Fallados:</b> \${TEST_COUNTS,var="fail"}</li>
                                    <li>📋 <b>Total Ejecutados:</b> \${TEST_COUNTS,var="total"}</li>
                                </ul>
                                <hr style="border: 0; border-top: 1px solid #eee; margin: 20px 0;">
                                <p>📸 <b>Evidencia en Allure:</b> <a href="${env.BUILD_URL}allure/" style="color: #dc3545; text-decoration: none; font-weight: bold;">Revisar Screenshots de errores</a></p>
                                <p>💻 <b>Logs:</b> <a href="${env.BUILD_URL}console" style="color: #007bff; text-decoration: none;">Ver log de errores en consola</a></p>
                            </body>
                         </html>"""
            )
        }
    }
}
