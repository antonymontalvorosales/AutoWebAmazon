pipeline {
    agent any

    tools {
        // Asegúrate de que este nombre sea igual al que pusiste en Global Tool Configuration
        maven 'Maven' 
        jdk 'Java17'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: 'https://github.com/antonymontalvorosales/AutoWebAmazon.git'
            }
        }

        stage('Build & Test') {
            steps {
                // Usamos el wrapper de Maven para mejor manejo de errores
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
            // Publica los resultados de JUnit primero para que currentBuild se actualice
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
        }
        
        success {
            script {
                // Definimos variables seguras por si fallan los resultados
                def totalTests = currentBuild.totalCount ?: 0
                def passed = currentBuild.passCount ?: 0
                
                emailext (
                    subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - SUCCESS ✅",
                    to: "antony.montalvo.rosales@gmail.com",
                    mimeType: 'text/html',
                    body: """<html>
                                <body style="font-family: Arial, sans-serif;">
                                    <h2 style="color: #28a745;">🚀 Build Exitoso</h2>
                                    <p>Hola Antony, la automatización en <b>Amazon</b> finalizó correctamente.</p>
                                    <p><b>Resumen de Ejecución:</b></p>
                                    <ul>
                                        <li>Tests Totales: ${totalTests}</li>
                                        <li>Tests Pasados: ${passed}</li>
                                    </ul>
                                    <p>👉 <a href="${env.BUILD_URL}">Ver detalles y Reporte Allure en Jenkins</a></p>
                                </body>
                             </html>"""
                )
            }
        }

        failure {
            script {
                def failed = currentBuild.failCount ?: 0
                
                emailext (
                    subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - FAILED ❌",
                    to: "antony.montalvo.rosales@gmail.com",
                    mimeType: 'text/html',
                    body: """<html>
                                <body style="font-family: Arial, sans-serif;">
                                    <h2 style="color: #dc3545;">⚠️ Build Fallido</h2>
                                    <p>Hola Antony, se detectaron errores en la ejecución.</p>
                                    <p><b>Tests fallidos:</b> ${failed}</p>
                                    <p>Por favor, revisa los screenshots adjuntos en el reporte Allure.</p>
                                    <p>👉 <a href="${env.BUILD_URL}console">Ver Logs de la Consola</a></p>
                                </body>
                             </html>"""
                )
            }
        }
    }
}
