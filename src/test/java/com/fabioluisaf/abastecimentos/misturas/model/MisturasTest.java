package com.fabioluisaf.abastecimentos.misturas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class MisturasTest {

  private final Misturas misturas =
      new Misturas(
          List.of(
              new MisturaGasolina(LocalDate.parse("2026-08-03"), new BigDecimal("0.320")),
              new MisturaGasolina(LocalDate.parse("2023-12-12"), new BigDecimal("0.275"))));

  @Test
  void usaAMisturaDaMaiorDataQueNaoPassaDaDataPedida() {
    assertEquals(new BigDecimal("0.275"), misturas.fracaoAlcoolEm(LocalDate.parse("2023-12-12")));
    assertEquals(new BigDecimal("0.275"), misturas.fracaoAlcoolEm(LocalDate.parse("2026-08-02")));
    assertEquals(new BigDecimal("0.320"), misturas.fracaoAlcoolEm(LocalDate.parse("2026-08-03")));
    assertEquals(new BigDecimal("0.320"), misturas.fracaoAlcoolEm(LocalDate.parse("2030-01-01")));
  }

  @Test
  void antesDaPrimeiraVigenciaUsaAPrimeiraMistura() {
    assertEquals(new BigDecimal("0.275"), misturas.fracaoAlcoolEm(LocalDate.parse("2023-11-10")));
  }

  @Test
  void exigePeloMenosUmaMistura() {
    assertThrows(IllegalArgumentException.class, () -> new Misturas(List.of()));
  }
}
