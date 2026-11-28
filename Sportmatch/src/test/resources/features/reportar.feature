Feature: Reportar contenido o perfiles
  Como usuario
  Quiero reportar actividades o perfiles inadecuados
  Para mantener una comunidad segura

  Scenario: El usuario reporta una actividad
    Given que el usuario inició sesión
    When selecciona "Reportar" en una actividad e indica el motivo
    Then el sistema registra el reporte con el estado "Pendiente"

  Scenario: El usuario envía un reporte sin motivo
    Given que el usuario inició sesión
    When envía el reporte sin seleccionar un motivo
    Then el sistema indica que debe completar los campos obligatorios
