package com.example.stand_up_app.api;

import com.example.stand_up_app.model.Show;

import java.sql.Date;
import java.time.LocalDate;

public record SpectacolRaspuns(int id, String titlu, LocalDate data, int bileteRamase, int pret, String artisti) {

    static SpectacolRaspuns din(Show show) {
        LocalDate data = new Date(show.getData().getTime()).toLocalDate();
        return new SpectacolRaspuns(show.getShowID(), show.getTitlu(), data,
                show.getNrBilete(), show.getPret(), show.getNumeArtisti());
    }
}
