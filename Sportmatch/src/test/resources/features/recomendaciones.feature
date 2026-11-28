Feature: Recibir recomendaciones de actividades
  Como jugador
  Quiero recibir recomendaciones
  Para descubrir actividades compatibles con mis preferencias

  Scenario: El jugador recibe actividades de su deporte y distrito
    Given que el jugador tiene como deporte favorito "Vóley" y vive en "Miraflores"
    When abre la sección "Recomendaciones"
    Then el sistema muestra primero las actividades de vóley en Miraflores
    And cada recomendación indica los motivos de la coincidencia
