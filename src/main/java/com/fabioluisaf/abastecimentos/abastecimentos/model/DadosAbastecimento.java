package com.fabioluisaf.abastecimentos.abastecimentos.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DadosAbastecimento(
    LocalDate data, int kmTotal, Combustivel gasolina, Combustivel alcool) {

  public BigDecimal litros() {
    return gasolina.litros().add(alcool.litros());
  }
}
