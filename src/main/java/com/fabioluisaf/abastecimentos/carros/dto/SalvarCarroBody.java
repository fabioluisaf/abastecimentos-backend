package com.fabioluisaf.abastecimentos.carros.dto;

import com.fabioluisaf.abastecimentos.carros.model.DadosCarro;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record SalvarCarroBody(
    @NotBlank @Size(max = 100) String nome,
    @NotNull @Positive @Digits(integer = 3, fraction = 3) BigDecimal capacidadeTanque,
    @NotNull @PositiveOrZero @DecimalMax("1") @Digits(integer = 1, fraction = 4)
        BigDecimal alcoolInicial) {

  public DadosCarro dados() {
    return new DadosCarro(nome.strip(), capacidadeTanque, alcoolInicial);
  }
}
