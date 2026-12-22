package com.example.kartingteam;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// Busca las coordenadas de una ciudad por su nombre (geocodificación de Open-Meteo)
public interface GeoApi {

    @GET("v1/search")
    Call<GeoRespuesta> buscar(
            @Query("name") String nombre,
            @Query("count") int cantidad,
            @Query("language") String idioma
    );
}