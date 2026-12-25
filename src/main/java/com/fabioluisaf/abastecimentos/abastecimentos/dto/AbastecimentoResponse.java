package com.fabioluisaf.abastecimentos.abastecimentos.dto;

import com.fabioluisaf.abastecimentos.abastecimentos.model.Abastecimento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AbastecimentoResponse(
    UUID id,
    LocalDate data,
    int kmTotal,
    BigDecimal precoGasolina,
    BigDecimal litrosGasolina,
    BigDecimal precoAlcool,
    BigDecimal litrosAlcool) {

  public static AbastecimentoResponse from(Abastecimento abastecimento) {
    return new AbastecimentoResponse(
        abastecimento.getId(),
        abastecimento.getData(),
        abastecimento.getKmTotal(),
        abastecimento.getPrecoGasolina(),
        abastecimento.getLitrosGasolina(),
        abastecimento.getPrecoAlcool(),
        abastecimento.getLitrosAlcool());
  }
}
