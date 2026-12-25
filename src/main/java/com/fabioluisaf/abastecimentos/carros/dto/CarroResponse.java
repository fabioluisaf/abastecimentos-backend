package com.fabioluisaf.abastecimentos.carros.dto;

import com.fabioluisaf.abastecimentos.carros.model.Carro;
import java.math.BigDecimal;
import java.util.UUID;

public record CarroResponse(
    UUID id, String nome, BigDecimal capacidadeTanque, BigDecimal alcoolInicial) {

  public static CarroResponse from(Carro carro) {
    return new CarroResponse(
        carro.getId(), carro.getNome(), carro.getCapacidadeTanque(), carro.getAlcoolInicial());
  }
}
