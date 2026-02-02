pipeline {
    agent any

    tools {
        // Asegúrate de que estos nombres coincidan con tu configuración en Jenkins -> Tools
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
                // Ejecuta los tests. Si fallan, el pipeline continúa a los reportes
                bat 'mvn clean test'
            }
        }

        stage('Allure Report') {
            steps {
                script {
                    // Genera el reporte visual a partir de los resultados en target
                    allure includeProperties: false, jdk: '', results: [[path: 'target/allure-results']]
                }
            }
        }
    }

    post {
        always {
            // Procesa los XML de JUnit para habilitar las estadísticas en el correo
            junit testResults: '**/target/surefire-reports/*.xml', allowEmptyResults: true
        }
        
        success {
            emailext (
                subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - SUCCESS ✅",
                to: "antony.montalvo.rosales@gmail.com",
                mimeType: 'text/html',
                body: """<html>
                            <body style="font-family: Arial, sans-serif; color: #333;">
                                <div style="background-color: #28a745; color: white; padding: 10px;">
                                    <h2>🚀 Build #${env.BUILD_NUMBER} Exitoso</h2>
                                </div>
                                <p>Hola Antony, la automatización finalizó correctamente.</p>
                                <p><b>Resumen de Tests:</b></p>
                                <ul>
                                    <li><b>Total:</b> \${TEST_COUNTS,var="total"}</li>
                                    <li><b>Pasados:</b> \${TEST_COUNTS,var="pass"}</li>
                                    <li><b>Fallados:</b> \${TEST_COUNTS,var="fail"}</li>
                                </ul>
                                <hr>
                                <p>📊 <b>Acceso al Reporte:</b> <a href="${env.BUILD_URL}allure/">Ver Allure Report Interactivo</a></p>
                                <p>🔗 <b>Detalles del Build:</b> <a href="${env.BUILD_URL}">Abrir en Jenkins</a></p>
                            </body>
                         </html>"""
            )
        }

        failure {
            emailext (
                subject: "[${env.JOB_NAME}] Build #${env.BUILD_NUMBER} - FAILED ❌",
                to: "antony.montalvo.rosales@gmail.com",
                mimeType: 'text/html',
                body: """<html>
                            <body style="font-family: Arial, sans-serif; color: #333;">
                                <div style="background-color: #dc3545; color: white; padding: 10px;">
                                    <h2>⚠️ Build #${env.BUILD_NUMBER} Fallido</h2>
                                </div>
                                <p>Se detectaron errores en la ejecución.</p>
                                <p><b>Resumen de Tests:</b></p>
                                <ul>
                                    <li><b>Fallados:</b> \${TEST_COUNTS,var="fail"}</li>
                                    <li><b>Total:</b> \${TEST_COUNTS,var="total"}</li>
                                </ul>
                                <hr>
                                <p>📸 <b>Ver evidencia:</b> <a href="${env.BUILD_URL}allure/">Revisar capturas en Allure</a></p>
                                <p>💻 <b>Logs:</b> <a href="${env.BUILD_URL}console">Ver consola de errores</a></p>
                            </body>
                         </html>"""
            )
        }
    }
}
