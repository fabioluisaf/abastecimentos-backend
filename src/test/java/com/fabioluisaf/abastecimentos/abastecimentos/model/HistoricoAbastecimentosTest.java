package com.fabioluisaf.abastecimentos.abastecimentos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.abastecimentos.carros.model.DadosCarro;
import com.fabioluisaf.abastecimentos.misturas.model.MisturaGasolina;
import com.fabioluisaf.abastecimentos.misturas.model.Misturas;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class HistoricoAbastecimentosTest {

  private static final Carro CELTA =
      new Carro(new DadosCarro("Celta", new BigDecimal("54"), new BigDecimal("0.4615")));

  private static final Misturas MISTURAS =
      new Misturas(
          List.of(
              new MisturaGasolina(LocalDate.parse("2023-12-12"), new BigDecimal("0.275")),
              new MisturaGasolina(LocalDate.parse("2026-08-03"), new BigDecimal("0.320"))));

  private final HistoricoAbastecimentos historico = new HistoricoAbastecimentos(CELTA, MISTURAS);

  @Test
  void oPrimeiroAbastecimentoSoTemOQueNaoDependeDoAnterior() {
    final var primeiro = historico.calcular(List.of(soGasolina())).getFirst();

    assertNull(primeiro.kmDesdeUltimo());
    assertNull(primeiro.intervaloDias());
    assertNull(primeiro.consumoKmPorLitro());
    assertNull(primeiro.consumoLitrosPorKm());
    assertNull(primeiro.custoPorKm());
    assertValor("30.972", primeiro.litros(), 3);
    assertValor("170.04", primeiro.totalPago(), 2);
    assertValor("5.49", primeiro.custoPorLitro(), 2);
  }

  @Test
  void alcoolNoTanqueBateComALinhaDaPlanilhaSemAlcool() {
    final var primeiro = historico.calcular(List.of(soGasolina())).getFirst();

    assertValor("19.145", primeiro.alcoolNoTanque(), 3);
    assertValor("0.3545", primeiro.fracaoAlcool(), 4);
  }

  @Test
  void consumoECustosBatemComAPlanilha() {
    final var segundo = historico.calcular(List.of(comAlcool(), soGasolina())).getLast();

    assertEquals(408, segundo.kmDesdeUltimo());
    assertEquals(17, segundo.intervaloDias());
    assertValor("11.169", segundo.consumoKmPorLitro(), 3);
    assertValor("0.08953676", segundo.consumoLitrosPorKm(), 8);
    assertValor("4.82", segundo.custoPorLitro(), 2);
    assertValor("0.43", segundo.custoPorKm(), 2);
    assertValor("175.91", segundo.totalPago(), 2);
  }

  @Test
  void alcoolNoTanqueUsaSoOsLitrosAbastecidosEAFracaoDoAnterior() {
    final var segundo = historico.calcular(List.of(soGasolina(), comAlcool())).getLast();

    assertValor("25.084", segundo.alcoolNoTanque(), 3);
    assertValor("0.4645", segundo.fracaoAlcool(), 4);
  }

  @Test
  void aContaDoAlcoolMostraCadaParcela() {
    final var conta = historico.calcular(List.of(soGasolina(), comAlcool())).getLast().alcool();

    assertValor("54", conta.capacidade(), 0);
    assertValor("0.3545", conta.fracaoAnterior(), 4);
    assertValor("17.469", conta.sobraNoTanque(), 3);
    assertValor("6.193", conta.daSobra(), 3);
    assertValor("12.200", conta.abastecido(), 3);
    assertValor("0.275", conta.misturaGasolina(), 3);
    assertValor("6.691", conta.daGasolina(), 3);
    assertEquals(
        0,
        conta.daSobra().add(conta.abastecido()).add(conta.daGasolina()).compareTo(conta.litros()));
  }

  @Test
  void oPrimeiroAbastecimentoParteDoAlcoolInicialDoCarro() {
    final var conta = historico.calcular(List.of(soGasolina())).getFirst().alcool();

    assertValor("0.4615", conta.fracaoAnterior(), 4);
    assertValor("23.028", conta.sobraNoTanque(), 3);
    assertValor("10.627", conta.daSobra(), 3);
    assertValor("8.517", conta.daGasolina(), 3);
  }

  @Test
  void aMisturaMudaNaDataDeVigencia() {
    final var terceiro =
        historico
            .calcular(
                List.of(
                    soGasolina(),
                    comAlcool(),
                    abastecer("2026-08-03", 195292, "5.49", "25.852", "3.59", "5")))
            .getLast();

    assertValor("24.025", terceiro.alcoolNoTanque(), 3);
    assertValor("0.4449", terceiro.fracaoAlcool(), 4);
  }

  private static void assertValor(String esperado, BigDecimal valor, int casas) {
    assertEquals(new BigDecimal(esperado), valor.setScale(casas, RoundingMode.HALF_UP));
  }

  private static Abastecimento soGasolina() {
    return abastecer("2024-04-16", 194551, "5.49", "30.972", "0", "0");
  }

  private static Abastecimento comAlcool() {
    return abastecer("2024-05-03", 194959, "5.49", "24.331", "3.47", "12.2");
  }

  private static Abastecimento abastecer(
      String data,
      int km,
      String precoGasolina,
      String litrosGasolina,
      String precoAlcool,
      String litrosAlcool) {
    return new Abastecimento(
        CELTA,
        new DadosAbastecimento(
            LocalDate.parse(data),
            km,
            new Combustivel(new BigDecimal(precoGasolina), new BigDecimal(litrosGasolina)),
            new Combustivel(new BigDecimal(precoAlcool), new BigDecimal(litrosAlcool))));
  }
}
