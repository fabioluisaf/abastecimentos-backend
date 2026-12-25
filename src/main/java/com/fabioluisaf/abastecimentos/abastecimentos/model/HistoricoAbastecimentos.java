package com.fabioluisaf.abastecimentos.abastecimentos.model;

import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.abastecimentos.misturas.model.Misturas;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class HistoricoAbastecimentos {

  private final Carro carro;
  private final Misturas misturas;

  public List<AbastecimentoCalculado> calcular(List<Abastecimento> abastecimentos) {
    final var calculados = new ArrayList<AbastecimentoCalculado>();
    final var capacidade = carro.getCapacidadeTanque();

    Abastecimento anterior = null;
    var fracaoAlcool = carro.getAlcoolInicial();

    for (final var atual : abastecimentos.stream().sorted(Abastecimento.CRONOLOGICA).toList()) {
      final var alcool =
          AlcoolNoTanque.de(
              atual, capacidade, fracaoAlcool, misturas.fracaoAlcoolEm(atual.getData()));

      fracaoAlcool = alcool.fracao();
      calculados.add(AbastecimentoCalculado.de(atual, anterior, alcool));
      anterior = atual;
    }

    return calculados;
  }
}
