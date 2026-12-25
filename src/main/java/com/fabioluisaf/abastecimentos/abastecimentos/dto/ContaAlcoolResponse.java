package com.fabioluisaf.abastecimentos.abastecimentos.dto;

import com.fabioluisaf.abastecimentos.abastecimentos.model.AlcoolNoTanque;
import java.math.BigDecimal;
import java.math.RoundingMode;

public record ContaAlcoolResponse(
    BigDecimal capacidadeTanque,
    BigDecimal fracaoAnterior,
    BigDecimal sobraNoTanque,
    BigDecimal alcoolDaSobra,
    BigDecimal alcoolAbastecido,
    BigDecimal misturaGasolina,
    BigDecimal alcoolDaGasolina) {

  public static ContaAlcoolResponse from(AlcoolNoTanque alcool) {
    return new ContaAlcoolResponse(
        alcool.capacidade(),
        alcool.fracaoAnterior().setScale(4, RoundingMode.HALF_UP),
        litros(alcool.sobraNoTanque()),
        litros(alcool.daSobra()),
        litros(alcool.abastecido()),
        alcool.misturaGasolina(),
        litros(alcool.daGasolina()));
  }

  private static BigDecimal litros(BigDecimal valor) {
    return valor.setScale(3, RoundingMode.HALF_UP);
  }
}
