Feature: Publicar y actualizar actividades
  Como organizador
  Quiero publicar y actualizar actividades deportivas
  Para conseguir jugadores para mis eventos

  Scenario: El organizador publica una actividad válida
    Given que el organizador inició sesión
    When completa nombre, deporte, ubicación, fecha futura, nivel y cupos
    And presiona "Publicar"
    Then la actividad se registra con el estado "Disponible"

  Scenario: El organizador ingresa una fecha pasada
    Given que el organizador inició sesión
    When registra una actividad con una fecha anterior a la actual
    Then el sistema muestra el mensaje "La fecha de la actividad debe ser posterior a la fecha actual."

  Scenario: Otro organizador intenta modificar la actividad
    Given que la actividad fue publicada por otro organizador
    When intenta actualizarla
    Then el sistema responde con el código 403
