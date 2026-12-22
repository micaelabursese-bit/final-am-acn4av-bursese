package com.example.kartingteam;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// Interfaz de Retrofit: describe el pedido a la API de clima Open-Meteo
public interface ClimaApi {

    @GET("v1/forecast")
    Call<ClimaRespuesta> clima(
            @Query("latitude") double latitud,
            @Query("longitude") double longitud,
            @Query("current") String campos
    );
}