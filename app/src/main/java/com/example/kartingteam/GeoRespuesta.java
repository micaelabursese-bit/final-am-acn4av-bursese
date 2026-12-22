package com.example.kartingteam;

import java.util.List;

// Modelo de la respuesta: { "results": [ { "name": "Rosario", "latitude": -32.9, "longitude": -60.6 } ] }
// Si no encuentra la ciudad, "results" no viene (queda null).
public class GeoRespuesta {

    public List<Lugar> results;

    public static class Lugar {
        public String name;
        public String admin1;
        public String country;
        public double latitude;
        public double longitude;
    }
}