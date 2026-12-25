package com.fabioluisaf.abastecimentos.abastecimentos.dto;

import com.fabioluisaf.abastecimentos.abastecimentos.model.AbastecimentoCalculado;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public record AbastecimentoResponse(
    UUID id,
    LocalDate data,
    int kmTotal,
    BigDecimal precoGasolina,
    BigDecimal litrosGasolina,
    BigDecimal precoAlcool,
    BigDecimal litrosAlcool,
    BigDecimal litros,
    BigDecimal totalPago,
    BigDecimal custoPorLitro,
    Integer kmDesdeUltimo,
    Integer intervaloDias,
    BigDecimal consumoKmPorLitro,
    BigDecimal consumoLitrosPorKm,
    BigDecimal custoPorKm,
    BigDecimal alcoolNoTanque,
    BigDecimal fracaoAlcool,
    ContaAlcoolResponse contaAlcool) {

  public static AbastecimentoResponse from(AbastecimentoCalculado calculado) {
    final var abastecimento = calculado.abastecimento();

    return new AbastecimentoResponse(
        abastecimento.getId(),
        abastecimento.getData(),
        abastecimento.getKmTotal(),
        abastecimento.getPrecoGasolina(),
        abastecimento.getLitrosGasolina(),
        abastecimento.getPrecoAlcool(),
        abastecimento.getLitrosAlcool(),
        arredondar(calculado.litros(), 3),
        arredondar(calculado.totalPago(), 2),
        arredondar(calculado.custoPorLitro(), 3),
        calculado.kmDesdeUltimo(),
        calculado.intervaloDias(),
        arredondar(calculado.consumoKmPorLitro(), 3),
        arredondar(calculado.consumoLitrosPorKm(), 4),
        arredondar(calculado.custoPorKm(), 3),
        arredondar(calculado.alcoolNoTanque(), 3),
        arredondar(calculado.fracaoAlcool(), 4),
        ContaAlcoolResponse.from(calculado.alcool()));
  }

  private static BigDecimal arredondar(BigDecimal valor, int casas) {
    return valor == null ? null : valor.setScale(casas, RoundingMode.HALF_UP);
  }
}
