package com.fabioluisaf.abastecimentos.abastecimentos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fabioluisaf.abastecimentos.abastecimentos.exception.AbastecimentoInvalidoException;
import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.abastecimentos.carros.model.DadosCarro;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AbastecimentoTest {

  private static final Carro CELTA =
      new Carro(new DadosCarro("Celta", new BigDecimal("54"), new BigDecimal("0.4777")));

  @Test
  void guardaOsDadosEZeraOPrecoDoCombustivelQueNaoEntrou() {
    final var abastecimento = abastecer("2024-04-16", 194551, "5.49", "30.972", "3.47", "0");

    assertEquals(LocalDate.parse("2024-04-16"), abastecimento.getData());
    assertEquals(194551, abastecimento.getKmTotal());
    assertEquals(new BigDecimal("5.49"), abastecimento.getPrecoGasolina());
    assertEquals(new BigDecimal("30.972"), abastecimento.getLitrosGasolina());
    assertEquals(BigDecimal.ZERO, abastecimento.getPrecoAlcool());
  }

  @Test
  void recusaAbastecimentoSemCombustivel() {
    assertCodigo(
        "ABASTECIMENTO_SEM_COMBUSTIVEL", () -> abastecer("2024-04-16", 1000, "5", "0", "3", "0"));
  }

  @Test
  void recusaCombustivelSemPreco() {
    assertCodigo("PRECO_OBRIGATORIO", () -> abastecer("2024-04-16", 1000, "0", "20", "3", "10"));
    assertCodigo("PRECO_OBRIGATORIO", () -> abastecer("2024-04-16", 1000, "5", "20", "0", "10"));
  }

  @Test
  void recusaMaisLitrosDoQueOTanqueComporta() {
    assertCodigo(
        "LITROS_ACIMA_DO_TANQUE", () -> abastecer("2024-04-16", 1000, "5", "44.001", "3", "10"));

    abastecer("2024-04-16", 1000, "5", "44", "3", "10");
  }

  @Test
  void kmTemDeCrescerComAData() {
    final var meio = abastecer("2024-04-16", 1000, "5", "20", "3", "10");

    assertFalse(meio.foraDeOrdemCom(abastecer("2024-04-10", 900, "5", "20", "3", "10")));
    assertFalse(meio.foraDeOrdemCom(abastecer("2024-04-20", 1100, "5", "20", "3", "10")));
    assertFalse(meio.foraDeOrdemCom(abastecer("2024-04-16", 1100, "5", "20", "3", "10")));

    assertTrue(meio.foraDeOrdemCom(abastecer("2024-04-10", 1100, "5", "20", "3", "10")));
    assertTrue(meio.foraDeOrdemCom(abastecer("2024-04-20", 900, "5", "20", "3", "10")));
    assertTrue(meio.foraDeOrdemCom(abastecer("2024-04-10", 1000, "5", "20", "3", "10")));
    assertTrue(meio.foraDeOrdemCom(abastecer("2024-04-16", 1000, "5", "20", "3", "10")));
  }

  private static void assertCodigo(String codigo, Runnable acao) {
    final var excecao = assertThrows(AbastecimentoInvalidoException.class, acao::run);

    assertEquals(codigo, excecao.getMessage());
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
