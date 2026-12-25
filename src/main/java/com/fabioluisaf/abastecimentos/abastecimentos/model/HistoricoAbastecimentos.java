package com.fabioluisaf.abastecimentos.abastecimentos.model;

import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.abastecimentos.misturas.model.Misturas;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class HistoricoAbastecimentos {

  private static final MathContext PRECISAO = MathContext.DECIMAL64;

  private final Carro carro;
  private final Misturas misturas;

  public List<AbastecimentoCalculado> calcular(List<Abastecimento> abastecimentos) {
    final var calculados = new ArrayList<AbastecimentoCalculado>();
    final var capacidade = carro.getCapacidadeTanque();

    Abastecimento anterior = null;
    var fracaoAlcool = carro.getAlcoolInicial();

    for (final var atual : abastecimentos.stream().sorted(Abastecimento.CRONOLOGICA).toList()) {
      final var alcoolNoTanque = alcoolNoTanque(atual, fracaoAlcool);

      fracaoAlcool = alcoolNoTanque.divide(capacidade, PRECISAO);
      calculados.add(AbastecimentoCalculado.de(atual, anterior, alcoolNoTanque, fracaoAlcool));
      anterior = atual;
    }

    return calculados;
  }

  private BigDecimal alcoolNoTanque(Abastecimento abastecimento, BigDecimal fracaoAnterior) {
    final var sobraNoTanque = carro.getCapacidadeTanque().subtract(abastecimento.litros());
    final var alcoolDaGasolina =
        abastecimento
            .getLitrosGasolina()
            .multiply(misturas.fracaoAlcoolEm(abastecimento.getData()));

    return sobraNoTanque
        .multiply(fracaoAnterior)
        .add(abastecimento.getLitrosAlcool())
        .add(alcoolDaGasolina);
  }
}
