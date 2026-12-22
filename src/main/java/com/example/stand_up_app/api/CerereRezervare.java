package com.example.stand_up_app.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CerereRezervare(@NotNull Integer showId, @NotNull @Positive Integer nrBilete) {
}
