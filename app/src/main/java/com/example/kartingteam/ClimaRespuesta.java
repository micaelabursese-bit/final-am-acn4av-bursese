package com.example.kartingteam;

import com.google.gson.annotations.SerializedName;

// Modelo de la respuesta JSON de Open-Meteo: { "current": { "temperature_2m": 22.3, "weather_code": 3 } }
public class ClimaRespuesta {

    public Actual current;

    public static class Actual {
        @SerializedName("temperature_2m")
        public double temperatura;

        @SerializedName("weather_code")
        public int codigo;
    }
}