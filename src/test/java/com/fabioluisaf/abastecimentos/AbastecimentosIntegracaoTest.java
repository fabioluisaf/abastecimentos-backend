package com.fabioluisaf.abastecimentos;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.starter.identidade.TailscaleProvedorIdentidade;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:abastecimentos;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "api.identidade.provedor=tailscale",
      "api.identidade.permitidos=ana@exemplo.com",
      "api.versao=1.2.3"
    })
@AutoConfigureMockMvc
class AbastecimentosIntegracaoTest {

  private static final String ANA = "ana@exemplo.com";

  private static final String CELTA =
      """
      {"nome":" Celta ","capacidadeTanque":54,"alcoolInicial":0.4777}
      """;

  @Autowired private MockMvc mvc;

  @Autowired private ObjectMapper mapper;

  @Autowired private JdbcTemplate jdbc;

  @Test
  void recusaQuemNaoSeIdentificaOuNaoEstaNaLista() throws Exception {
    mvc.perform(get("/carros"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.dados.mensagem").value("NAO_AUTENTICADO"));

    mvc.perform(
            get("/carros").header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "bia@exemplo.com"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.dados.mensagem").value("ACESSO_NEGADO"));
  }

  @Test
  void aMigrationTrazAsMisturasDaGasolina() {
    final var misturas =
        jdbc.queryForList(
            "select vigente_desde || ' ' || fracao_alcool from misturas_gasolina order by 1",
            String.class);

    assertEquals(List.of("2023-12-12 0.275", "2026-08-03 0.320"), misturas);
  }

  @Test
  void cadastraEditaEExcluiCarro() throws Exception {
    final var id = criarCarro();

    enviar(get("/carros/" + id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.versao").value("1.2.3"))
        .andExpect(jsonPath("$.dados.nome").value("Celta"))
        .andExpect(jsonPath("$.dados.capacidadeTanque").value(54.0))
        .andExpect(jsonPath("$.dados.alcoolInicial").value(0.4777));

    enviar(
            put("/carros/" + id),
            """
            {"nome":"Celta 2010","capacidadeTanque":50,"alcoolInicial":0.5}
            """)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.nome").value("Celta 2010"));

    enviar(
            post("/carros"),
            """
            {"nome":" ","capacidadeTanque":0,"alcoolInicial":1.5}
            """)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.errosValidacao", hasSize(3)));

    enviar(delete("/carros/" + id)).andExpect(status().isNoContent());
    enviar(get("/carros/" + id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.dados.mensagem").value("CARRO_NAO_ENCONTRADO"));
  }

  @Test
  void listaOsAbastecimentosDeCadaCarroDoMaisNovoParaOMaisAntigo() throws Exception {
    final var abastecimentos = "/carros/" + criarCarro() + "/abastecimentos";
    final var doOutroCarro = "/carros/" + criarCarro() + "/abastecimentos";

    enviar(post(abastecimentos), abastecimento("2024-04-16", 194551, "5.49", "30.972", "3.47", "0"))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.dados.precoAlcool").value(0));

    criar(abastecimentos, abastecimento("2024-05-03", 194959, "5.49", "24.331", "3.47", "12.2"));

    enviar(get(abastecimentos))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados", hasSize(2)))
        .andExpect(jsonPath("$.dados[0].data").value("2024-05-03"))
        .andExpect(jsonPath("$.dados[0].kmTotal").value(194959))
        .andExpect(jsonPath("$.dados[0].precoGasolina").value(5.49))
        .andExpect(jsonPath("$.dados[0].litrosAlcool").value(12.2))
        .andExpect(jsonPath("$.dados[1].data").value("2024-04-16"));

    enviar(get(doOutroCarro)).andExpect(jsonPath("$.dados", hasSize(0)));
  }

  @Test
  void devolveOsCalculosDeCadaAbastecimento() throws Exception {
    final var carro =
        criar(
            "/carros",
            """
            {"nome":"Celta","capacidadeTanque":54,"alcoolInicial":0.4615}
            """);
    final var abastecimentos = "/carros/" + carro + "/abastecimentos";

    enviar(post(abastecimentos), abastecimento("2024-04-16", 194551, "5.49", "30.972", "0", "0"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dados.kmDesdeUltimo").isEmpty())
        .andExpect(jsonPath("$.dados.consumoKmPorLitro").isEmpty())
        .andExpect(jsonPath("$.dados.totalPago").value(170.04))
        .andExpect(jsonPath("$.dados.alcoolNoTanque").value(19.145))
        .andExpect(jsonPath("$.dados.fracaoAlcool").value(0.3545))
        .andExpect(jsonPath("$.dados.contaAlcool.capacidadeTanque").value(54))
        .andExpect(jsonPath("$.dados.contaAlcool.fracaoAnterior").value(0.4615))
        .andExpect(jsonPath("$.dados.contaAlcool.sobraNoTanque").value(23.028))
        .andExpect(jsonPath("$.dados.contaAlcool.alcoolDaSobra").value(10.627))
        .andExpect(jsonPath("$.dados.contaAlcool.alcoolAbastecido").value(0.0))
        .andExpect(jsonPath("$.dados.contaAlcool.misturaGasolina").value(0.275))
        .andExpect(jsonPath("$.dados.contaAlcool.alcoolDaGasolina").value(8.517));

    enviar(
            post(abastecimentos),
            abastecimento("2024-05-03", 194959, "5.49", "24.331", "3.47", "12.2"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dados.litros").value(36.531))
        .andExpect(jsonPath("$.dados.totalPago").value(175.91))
        .andExpect(jsonPath("$.dados.custoPorLitro").value(4.815))
        .andExpect(jsonPath("$.dados.kmDesdeUltimo").value(408))
        .andExpect(jsonPath("$.dados.intervaloDias").value(17))
        .andExpect(jsonPath("$.dados.consumoKmPorLitro").value(11.169))
        .andExpect(jsonPath("$.dados.consumoLitrosPorKm").value(0.0895))
        .andExpect(jsonPath("$.dados.custoPorKm").value(0.431))
        .andExpect(jsonPath("$.dados.alcoolNoTanque").value(25.084))
        .andExpect(jsonPath("$.dados.fracaoAlcool").value(0.4645));

    enviar(get(abastecimentos))
        .andExpect(jsonPath("$.dados[0].fracaoAlcool").value(0.4645))
        .andExpect(jsonPath("$.dados[1].fracaoAlcool").value(0.3545));
  }

  @Test
  void editaEExcluiAbastecimentoSoPeloCarroDele() throws Exception {
    final var abastecimentos = "/carros/" + criarCarro() + "/abastecimentos";
    final var doOutroCarro = "/carros/" + criarCarro() + "/abastecimentos";
    final var id =
        criar(abastecimentos, abastecimento("2024-04-16", 194551, "5.49", "30.972", "0", "0"));
    final var edicao = abastecimento("2024-04-17", 194560, "5.59", "20", "3.47", "10");

    enviar(put(doOutroCarro + "/" + id), edicao)
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.dados.mensagem").value("ABASTECIMENTO_NAO_ENCONTRADO"));

    enviar(put(abastecimentos + "/" + id), edicao)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.id").value(id))
        .andExpect(jsonPath("$.dados.data").value("2024-04-17"))
        .andExpect(jsonPath("$.dados.litrosAlcool").value(10.0));

    enviar(delete(doOutroCarro + "/" + id)).andExpect(status().isNotFound());
    enviar(delete(abastecimentos + "/" + id)).andExpect(status().isNoContent());
    enviar(get(abastecimentos)).andExpect(jsonPath("$.dados", hasSize(0)));
  }

  @Test
  void recusaAbastecimentoInvalido() throws Exception {
    final var carro = criarCarro();
    final var abastecimentos = "/carros/" + carro + "/abastecimentos";
    final var primeiro =
        criar(abastecimentos, abastecimento("2024-04-16", 194551, "5.49", "30", "0", "0"));

    criar(abastecimentos, abastecimento("2024-05-03", 194959, "5.49", "30", "0", "0"));

    recusar(post(abastecimentos), abastecimento("2024-05-10", 194900, "5.49", "30", "0", "0"))
        .andExpect(jsonPath("$.dados.mensagem").value("KM_FORA_DE_ORDEM"));
    recusar(
            put(abastecimentos + "/" + primeiro),
            abastecimento("2024-04-16", 194959, "5.49", "30", "0", "0"))
        .andExpect(jsonPath("$.dados.mensagem").value("KM_FORA_DE_ORDEM"));
    recusar(post(abastecimentos), abastecimento("2024-05-10", 195300, "5.49", "0", "3.47", "0"))
        .andExpect(jsonPath("$.dados.mensagem").value("ABASTECIMENTO_SEM_COMBUSTIVEL"));
    recusar(post(abastecimentos), abastecimento("2024-05-10", 195300, "0", "30", "0", "0"))
        .andExpect(jsonPath("$.dados.mensagem").value("PRECO_OBRIGATORIO"));
    recusar(post(abastecimentos), abastecimento("2024-05-10", 195300, "5.49", "50", "3.47", "5"))
        .andExpect(jsonPath("$.dados.mensagem").value("LITROS_ACIMA_DO_TANQUE"));
    recusar(post(abastecimentos), abastecimento("2024-05-10", 0, "5.4912", "-1", "3.47", "5"))
        .andExpect(jsonPath("$.dados.errosValidacao", hasSize(3)));
    recusar(
            put("/carros/" + carro),
            """
            {"nome":"Celta","capacidadeTanque":29,"alcoolInicial":0.5}
            """)
        .andExpect(jsonPath("$.dados.mensagem").value("TANQUE_MENOR_QUE_ABASTECIMENTO"));

    enviar(get(abastecimentos)).andExpect(jsonPath("$.dados", hasSize(2)));
  }

  @Test
  void excluirOCarroLevaOsAbastecimentosJunto() throws Exception {
    final var carro = criarCarro();

    criar(
        "/carros/" + carro + "/abastecimentos",
        abastecimento("2024-04-16", 194551, "5.49", "30", "0", "0"));

    enviar(delete("/carros/" + carro)).andExpect(status().isNoContent());

    assertEquals(
        0,
        jdbc.queryForObject(
            "select count(*) from abastecimentos where carro_id = ?",
            Integer.class,
            UUID.fromString(carro)));
  }

  private String criarCarro() throws Exception {
    return criar("/carros", CELTA);
  }

  private String criar(String caminho, String corpo) throws Exception {
    final var resposta =
        enviar(post(caminho), corpo).andExpect(status().isCreated()).andReturn().getResponse();

    return mapper.readTree(resposta.getContentAsString()).at("/dados/id").asString();
  }

  private ResultActions recusar(MockHttpServletRequestBuilder requisicao, String corpo)
      throws Exception {
    return enviar(requisicao, corpo).andExpect(status().isBadRequest());
  }

  private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String corpo)
      throws Exception {
    return enviar(requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo));
  }

  private ResultActions enviar(MockHttpServletRequestBuilder requisicao) throws Exception {
    return mvc.perform(requisicao.header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, ANA));
  }

  private static String abastecimento(
      String data,
      int km,
      String precoGasolina,
      String litrosGasolina,
      String precoAlcool,
      String litrosAlcool) {
    return """
    {"data":"%s","kmTotal":%d,"precoGasolina":%s,"litrosGasolina":%s,"precoAlcool":%s,"litrosAlcool":%s}
    """
        .formatted(data, km, precoGasolina, litrosGasolina, precoAlcool, litrosAlcool);
  }
}
