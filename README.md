# 🛒 AutoWebAmazon

Framework de automatización de pruebas para Amazon, diseñado bajo el patrón de diseño Page Object Model (POM) utilizando el stack tecnológico de Selenium, Cucumber y Java.

Este proyecto ofrece un entorno robusto, escalable y fácil de mantener, optimizado para ejecuciones en paralelo y preparado para integración continua (CI/CD).

---

## 📂 Estructura del Proyecto

El proyecto sigue el estándar de Maven para la separación de responsabilidades:

AutoWebAmazon/
├── src/
│   ├── main/java/com/amazon/autoweb/
│   │   ├── config/             # Configuración del WebDriver (DriverFactory)
│   │   ├── pages/              # Page Objects (Locators y métodos de acción)
│   │   └── utils/              # Lectores de CSV, Excel y Helpers de esperas
│   │
│   └── test/
│       ├── java/com/amazon/autoweb/
│       │   ├── hooks/          # Hooks de Cucumber (Screenshots, Setup/Teardown)
│       │   ├── runner/         # Clase Runner para JUnit/TestNG
│       │   └── steps/          # Step Definitions (Mapeo de Gherkin a Java)
│       │
│       └── resources/          # Recursos de pruebas
│           ├── features/       # Escenarios de prueba en Gherkin (.feature)
│           ├── config/         # Propiedades del entorno (.properties)
│           └── data/           # Data Driven Testing (testdata.csv)
│
├── target/                     # Reportes generados y artefactos de compilación
├── pom.xml                     # Gestión de dependencias (Maven)
└── README.md                   # Documentación del proyecto

---

## 🛠️ Tecnologías y Herramientas

| Categoría         | Herramienta               |
| :---------------- | :------------------------ |
| Lenguaje          | Java 17                   |
| Automatización    | Selenium WebDriver 4.x    |
| Framework BDD     | Cucumber con Gherkin      |
| Gestor de Pruebas | JUnit 4                   |
| Build Tool        | Maven                     |
| CI/CD             | Jenkins / GitHub Actions  |
| Reportes          | Cucumber Reports          |

---

## ⚙️ Arquitectura de Pruebas

El flujo de ejecución está diseñado para ser Data-Driven, extrayendo la información desde archivos externos para validar múltiples casos de prueba con un solo escenario.

1. Feature File: Define el comportamiento del usuario en lenguaje Gherkin.
2. Step Definitions: Actúa como puente entre el lenguaje natural y el código Java.
3. Page Objects: Centraliza los selectores y lógica de la UI para facilitar el mantenimiento.
4. CSV Data: Inyecta los parámetros de búsqueda (productos, filtros, rangos de precio) de forma dinámica.

---

## ▶️ Ejecución Local

### Requisitos Previos
* Java JDK 11 o superior.
* Maven instalado y configurado en las variables de entorno.
* Google Chrome actualizado a la última versión.

### Pasos para ejecutar
1. Clonar el repositorio:
   git clone https://github.com/antonymontalvorosales/AutoWebAmazon.git
   cd AutoWebAmazon

2. Ejecutar todos los tests mediante Maven:
   mvn clean test

3. Ejecutar un feature específico:
   mvn test -Dcucumber.options="src/test/resources/features/buscar_producto.feature"

---

## 📊 Reportes y Resultados

Tras cada ejecución, el framework genera evidencias automáticas:

* Cucumber HTML Report: Ubicado en target/cucumber-reports/index.html.
* Captura de Pantalla: En caso de fallo, el sistema realiza un screenshot automático y lo adjunta al reporte para facilitar el análisis de errores (Debugging).
* Logs de Consola: Detalle del paso a paso de cada caso de prueba procesado desde el archivo CSV.

---

## 📧 Integración Continua (Jenkins)
Este proyecto está preparado para pipelines de CI/CD:
* Ejecución desatendida: Configurado para correr en modo headless si es necesario.
* Notificaciones: Integración con Email Extension Plugin para enviar el estado del build y reportes adjuntos.

---
Desarrollado por Antony Montalvo Rosales