package com.example.Sportmatch.Util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public class Fechas {

    public static final List<String> DIAS = List.of(
            "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO");

    public static Integer calcularEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return null;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public static String nombreDia(DayOfWeek dia) {
        return DIAS.get(dia.getValue() - 1);
    }
}
