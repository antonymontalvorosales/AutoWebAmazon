@Regression
Feature: Búsqueda y filtrado de productos en Amazon
  Como usuario de Amazon
  Quiero realizar búsquedas con filtros y ordenamientos
  Para validar que los resultados se muestran correctamente

  @AllCases
  Scenario: Buscar productos en Amazon con todos los criterios definidos en el CSV
    Given el usuario carga todos los datos del CSV y ejecuta cada caso
    When busca el producto del CSV
    And aplica el filtro de marca del CSV
    And aplica el rango de precios del CSV
    Then verifica que se muestran resultados para la búsqueda
    And ordena los productos del CSV