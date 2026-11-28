Feature: Solicitar una plaza en una actividad deportiva
  Como jugador
  Quiero solicitar una plaza en una actividad
  Para participar en un partido con otros jugadores

  Scenario: El jugador se une a una actividad con cupos disponibles
    Given que el jugador inició sesión
    And la actividad "Pichanga de fútbol 7" tiene cupos disponibles
    When el jugador presiona "Participar"
    Then el sistema registra su inscripción como "Confirmado"
    And los cupos disponibles disminuyen en uno

  Scenario: El jugador intenta unirse a una actividad sin cupos
    Given que el jugador inició sesión
    And la actividad "Dobles de tenis" tiene el estado "Cupos Llenos"
    When el jugador intenta participar
    Then el sistema muestra el mensaje "La actividad no está disponible para nuevas inscripciones."

  Scenario: El jugador intenta unirse dos veces
    Given que el jugador ya está inscrito en la actividad
    When vuelve a solicitar una plaza
    Then el sistema muestra el mensaje "Ya estás inscrito en esta actividad."
