package com.example.stand_up_app.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Limitele de lungime corespund coloanelor din V1__schema.sql; BCrypt accepta cel mult 72 de octeti. */
public record CerereInregistrare(
        @NotBlank @Size(max = 100) String nume,
        @NotBlank @Size(max = 100) String prenume,
        @NotBlank @Email @Size(max = 255) String email,
        @NotNull @Pattern(regexp = "\\d{10}", message = "trebuie sa aiba 10 cifre") String telefon,
        @NotBlank @Size(max = 50) String username,
        @NotNull @Pattern(regexp = "[\\x20-\\x7E]{6,72}", message = "trebuie sa aiba 6-72 de caractere, fara diacritice") String parola) {
}
