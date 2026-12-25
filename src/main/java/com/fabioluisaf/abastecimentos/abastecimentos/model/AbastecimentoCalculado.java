package com.fabioluisaf.abastecimentos.abastecimentos.model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.temporal.ChronoUnit;

public record AbastecimentoCalculado(
    Abastecimento abastecimento,
    Integer kmDesdeUltimo,
    Integer intervaloDias,
    AlcoolNoTanque alcool) {

  private static final MathContext PRECISAO = MathContext.DECIMAL64;

  public static AbastecimentoCalculado de(
      Abastecimento abastecimento, Abastecimento anterior, AlcoolNoTanque alcool) {

    if (anterior == null) {
      return new AbastecimentoCalculado(abastecimento, null, null, alcool);
    }

    return new AbastecimentoCalculado(
        abastecimento,
        abastecimento.getKmTotal() - anterior.getKmTotal(),
        (int) ChronoUnit.DAYS.between(anterior.getData(), abastecimento.getData()),
        alcool);
  }

  public BigDecimal alcoolNoTanque() {
    return alcool.litros();
  }

  public BigDecimal fracaoAlcool() {
    return alcool.fracao();
  }

  public BigDecimal litros() {
    return abastecimento.litros();
  }

  public BigDecimal totalPago() {
    return abastecimento.totalPago();
  }

  public BigDecimal custoPorLitro() {
    return totalPago().divide(litros(), PRECISAO);
  }

  public BigDecimal consumoKmPorLitro() {
    return kmDesdeUltimo == null ? null : km().divide(litros(), PRECISAO);
  }

  public BigDecimal consumoLitrosPorKm() {
    return kmDesdeUltimo == null ? null : litros().divide(km(), PRECISAO);
  }

  public BigDecimal custoPorKm() {
    return kmDesdeUltimo == null ? null : totalPago().divide(km(), PRECISAO);
  }

  private BigDecimal km() {
    return BigDecimal.valueOf(kmDesdeUltimo);
  }
}
