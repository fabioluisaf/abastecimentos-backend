package com.fabioluisaf.abastecimentos.abastecimentos.dto;

import com.fabioluisaf.abastecimentos.abastecimentos.model.Combustivel;
import com.fabioluisaf.abastecimentos.abastecimentos.model.DadosAbastecimento;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SalvarAbastecimentoBody(
    @NotNull LocalDate data,
    @NotNull @Positive Integer kmTotal,
    @NotNull @PositiveOrZero @Digits(integer = 3, fraction = 3) BigDecimal precoGasolina,
    @NotNull @PositiveOrZero @Digits(integer = 3, fraction = 3) BigDecimal litrosGasolina,
    @NotNull @PositiveOrZero @Digits(integer = 3, fraction = 3) BigDecimal precoAlcool,
    @NotNull @PositiveOrZero @Digits(integer = 3, fraction = 3) BigDecimal litrosAlcool) {

  public DadosAbastecimento dados() {
    return new DadosAbastecimento(
        data,
        kmTotal,
        new Combustivel(precoGasolina, litrosGasolina),
        new Combustivel(precoAlcool, litrosAlcool));
  }
}
