package com.fabioluisaf.abastecimentos.abastecimentos.model;

import java.math.BigDecimal;

public record Combustivel(BigDecimal preco, BigDecimal litros) {

  public Combustivel {
    if (litros.signum() == 0) {
      preco = BigDecimal.ZERO;
    }
  }

  public boolean semPreco() {
    return litros.signum() > 0 && preco.signum() == 0;
  }
}
