package com.example.stand_up_app.api;

import java.util.Map;

public record RezervareRaspuns(int id, String spectacol, int nrBilete, int pretTotal, boolean platita) {

    static RezervareRaspuns din(Map<String, Object> rand) {
        return new RezervareRaspuns(
                ((Number) rand.get("RezervareID")).intValue(),
                (String) rand.get("Titlu"),
                ((Number) rand.get("NrBilete")).intValue(),
                ((Number) rand.get("PretTotal")).intValue(),
                "PLATIT".equals(rand.get("Status")));
    }
}
