package com.bastianramos.chavo;

import java.util.Locale;

public class TimeUtils {
    public static String formatoReloj(long milisegundos) {
        long minutos = milisegundos / 60000L;
        long segundos = (milisegundos % 60000L) / 1000L;
        return String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos);
    }

    public static String tiempoHablado(long milisegundos) {
        long minutos = milisegundos / 60000L;
        long segundos = (milisegundos % 60000L) / 1000L;
        if (minutos == 0) {
            if (segundos == 1) {
                return "1 segundo";
            }
            if (segundos == 0) {
                return "0 segundos";
            }
            return segundos + " segundos";
        }
        if (minutos == 1) {
            if (segundos == 0) {
                return "1 minuto";
            }
            if (segundos == 1) {
                return "1 minuto con 1 segundo";
            }
            return "1 minuto con " + segundos + " segundos";
        }
        if (segundos == 0) {
            return minutos + " minutos";
        }
        if (segundos == 1) {
            return minutos + " minutos con 1 segundo";
        }
        return minutos + " minutos con " + segundos + " segundos";
    }
}
