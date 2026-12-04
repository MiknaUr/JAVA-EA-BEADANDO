package hu.nje.beadando.model;

import java.time.LocalDate;

public record Arfolyam(LocalDate datum, int egyseg, double ertek) {
}
