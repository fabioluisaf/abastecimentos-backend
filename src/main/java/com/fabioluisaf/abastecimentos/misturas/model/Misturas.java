package com.fabioluisaf.abastecimentos.misturas.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record Misturas(List<MisturaGasolina> emOrdem) {

  public Misturas {
    if (emOrdem.isEmpty()) {
      throw new IllegalArgumentException("Nenhuma mistura de gasolina cadastrada");
    }

    emOrdem =
        emOrdem.stream().sorted(Comparator.comparing(MisturaGasolina::getVigenteDesde)).toList();
  }

  public BigDecimal fracaoAlcoolEm(LocalDate data) {
    return emOrdem.stream()
        .filter(mistura -> mistura.valeEm(data))
        .reduce((anterior, posterior) -> posterior)
        .orElse(emOrdem.getFirst())
        .getFracaoAlcool();
  }
}
