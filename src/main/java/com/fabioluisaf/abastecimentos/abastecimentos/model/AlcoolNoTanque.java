package com.fabioluisaf.abastecimentos.abastecimentos.model;

import java.math.BigDecimal;
import java.math.MathContext;

public record AlcoolNoTanque(
    BigDecimal capacidade,
    BigDecimal fracaoAnterior,
    BigDecimal sobraNoTanque,
    BigDecimal abastecido,
    BigDecimal litrosGasolina,
    BigDecimal misturaGasolina) {

  private static final MathContext PRECISAO = MathContext.DECIMAL64;

  public static AlcoolNoTanque de(
      Abastecimento abastecimento,
      BigDecimal capacidade,
      BigDecimal fracaoAnterior,
      BigDecimal misturaGasolina) {

    return new AlcoolNoTanque(
        capacidade,
        fracaoAnterior,
        capacidade.subtract(abastecimento.litros()),
        abastecimento.getLitrosAlcool(),
        abastecimento.getLitrosGasolina(),
        misturaGasolina);
  }

  public BigDecimal daSobra() {
    return sobraNoTanque.multiply(fracaoAnterior);
  }

  public BigDecimal daGasolina() {
    return litrosGasolina.multiply(misturaGasolina);
  }

  public BigDecimal litros() {
    return daSobra().add(abastecido).add(daGasolina());
  }

  public BigDecimal fracao() {
    return litros().divide(capacidade, PRECISAO);
  }
}
