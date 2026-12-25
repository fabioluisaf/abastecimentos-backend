package com.fabioluisaf.abastecimentos.abastecimentos.model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.temporal.ChronoUnit;

public record AbastecimentoCalculado(
    Abastecimento abastecimento,
    Integer kmDesdeUltimo,
    Integer intervaloDias,
    BigDecimal alcoolNoTanque,
    BigDecimal fracaoAlcool) {

  private static final MathContext PRECISAO = MathContext.DECIMAL64;

  public static AbastecimentoCalculado de(
      Abastecimento abastecimento,
      Abastecimento anterior,
      BigDecimal alcoolNoTanque,
      BigDecimal fracaoAlcool) {

    if (anterior == null) {
      return new AbastecimentoCalculado(abastecimento, null, null, alcoolNoTanque, fracaoAlcool);
    }

    return new AbastecimentoCalculado(
        abastecimento,
        abastecimento.getKmTotal() - anterior.getKmTotal(),
        (int) ChronoUnit.DAYS.between(anterior.getData(), abastecimento.getData()),
        alcoolNoTanque,
        fracaoAlcool);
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
