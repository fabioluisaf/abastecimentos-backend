package com.fabioluisaf.abastecimentos.abastecimentos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fabioluisaf.abastecimentos.abastecimentos.dto.SalvarAbastecimentoBody;
import com.fabioluisaf.abastecimentos.abastecimentos.exception.AbastecimentoInvalidoException;
import com.fabioluisaf.abastecimentos.abastecimentos.exception.AbastecimentoNaoEncontradoException;
import com.fabioluisaf.abastecimentos.abastecimentos.model.Abastecimento;
import com.fabioluisaf.abastecimentos.abastecimentos.model.AbastecimentoCalculado;
import com.fabioluisaf.abastecimentos.abastecimentos.repository.AbastecimentoRepository;
import com.fabioluisaf.abastecimentos.carros.exception.CarroNaoEncontradoException;
import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.abastecimentos.carros.model.DadosCarro;
import com.fabioluisaf.abastecimentos.carros.service.CarroService;
import com.fabioluisaf.abastecimentos.misturas.model.MisturaGasolina;
import com.fabioluisaf.abastecimentos.misturas.repository.MisturaGasolinaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AbastecimentoServiceTest {

  private static final UUID CARRO_ID = UUID.randomUUID();

  private final Carro celta =
      new Carro(new DadosCarro("Celta", new BigDecimal("54"), new BigDecimal("0.4777")));

  private AbastecimentoRepository repository;
  private MisturaGasolinaRepository misturaRepository;
  private CarroService carroService;
  private AbastecimentoService service;

  @BeforeEach
  void configurar() {
    repository = mock(AbastecimentoRepository.class);
    misturaRepository = mock(MisturaGasolinaRepository.class);
    carroService = mock(CarroService.class);
    service = new AbastecimentoService(repository, misturaRepository, carroService);

    when(misturaRepository.findAll())
        .thenReturn(
            List.of(new MisturaGasolina(LocalDate.parse("2023-12-12"), new BigDecimal("0.275"))));

    when(carroService.buscar(CARRO_ID)).thenReturn(celta);
    when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
  }

  @Test
  void criaOAbastecimentoNoCarro() {
    existem(corpo("2024-04-16", 194551));

    final var criado = service.criar(CARRO_ID, corpo("2024-05-03", 194959));

    assertEquals(celta, criado.abastecimento().getCarro());
    assertEquals(194959, criado.abastecimento().getKmTotal());
    assertEquals(408, criado.kmDesdeUltimo());
    assertEquals(17, criado.intervaloDias());
    verify(repository).save(criado.abastecimento());
  }

  @Test
  void recusaCriarComKmMenorQueOAnterior() {
    existem(corpo("2024-04-16", 194551));

    assertCodigo("KM_FORA_DE_ORDEM", () -> service.criar(CARRO_ID, corpo("2024-05-03", 194000)));
    verify(repository, never()).save(any());
  }

  @Test
  void recusaCriarEmCarroInexistente() {
    final var outroCarro = UUID.randomUUID();

    when(carroService.buscar(outroCarro)).thenThrow(new CarroNaoEncontradoException());

    assertThrows(
        CarroNaoEncontradoException.class,
        () -> service.criar(outroCarro, corpo("2024-05-03", 194959)));
    assertThrows(CarroNaoEncontradoException.class, () -> service.listar(outroCarro));
  }

  @Test
  void atualizaSemCompararOAbastecimentoComEleMesmo() {
    final var id = UUID.randomUUID();
    final var existentes = existem(corpo("2024-04-16", 194551), corpo("2024-05-03", 194959));

    when(repository.findByIdAndCarroId(id, CARRO_ID)).thenReturn(Optional.of(existentes.get(1)));

    final var atualizado = service.atualizar(CARRO_ID, id, corpo("2024-05-04", 194960));

    assertEquals(LocalDate.parse("2024-05-04"), atualizado.abastecimento().getData());
    assertEquals(409, atualizado.kmDesdeUltimo());
    assertEquals(18, atualizado.intervaloDias());
  }

  @Test
  void listaDoMaisNovoParaOMaisAntigoComOsCalculos() {
    existem(corpo("2024-04-16", 194551), corpo("2024-05-03", 194959));

    final var lista = service.listar(CARRO_ID);

    assertEquals(List.of(194959, 194551), kms(lista));
    assertEquals(408, lista.get(0).kmDesdeUltimo());
    assertNull(lista.get(1).kmDesdeUltimo());
  }

  @Test
  void recusaAtualizarParaAntesDoAnterior() {
    final var id = UUID.randomUUID();
    final var existentes = existem(corpo("2024-04-16", 194551), corpo("2024-05-03", 194959));

    when(repository.findByIdAndCarroId(id, CARRO_ID)).thenReturn(Optional.of(existentes.get(1)));

    assertCodigo(
        "KM_FORA_DE_ORDEM", () -> service.atualizar(CARRO_ID, id, corpo("2024-04-10", 194959)));
    verify(repository, never()).save(any());
  }

  @Test
  void naoEncontraAbastecimentoDeOutroCarro() {
    final var id = UUID.randomUUID();

    when(repository.findByIdAndCarroId(id, CARRO_ID)).thenReturn(Optional.empty());

    assertThrows(
        AbastecimentoNaoEncontradoException.class,
        () -> service.atualizar(CARRO_ID, id, corpo("2024-05-03", 194959)));
    assertThrows(AbastecimentoNaoEncontradoException.class, () -> service.excluir(CARRO_ID, id));
  }

  private List<Abastecimento> existem(SalvarAbastecimentoBody... corpos) {
    final var existentes =
        List.of(corpos).stream().map(corpo -> new Abastecimento(celta, corpo.dados())).toList();

    when(repository.findAllByCarroId(CARRO_ID)).thenReturn(existentes);

    return existentes;
  }

  private static List<Integer> kms(List<AbastecimentoCalculado> lista) {
    return lista.stream().map(calculado -> calculado.abastecimento().getKmTotal()).toList();
  }

  private static void assertCodigo(String codigo, Runnable acao) {
    final var excecao = assertThrows(AbastecimentoInvalidoException.class, acao::run);

    assertEquals(codigo, excecao.getMessage());
  }

  private static SalvarAbastecimentoBody corpo(String data, int km) {
    return new SalvarAbastecimentoBody(
        LocalDate.parse(data),
        km,
        new BigDecimal("5.49"),
        new BigDecimal("24.331"),
        new BigDecimal("3.47"),
        new BigDecimal("12.2"));
  }
}
