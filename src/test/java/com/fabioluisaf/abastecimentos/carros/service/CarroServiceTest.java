package com.fabioluisaf.abastecimentos.carros.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fabioluisaf.abastecimentos.abastecimentos.repository.AbastecimentoRepository;
import com.fabioluisaf.abastecimentos.carros.dto.SalvarCarroBody;
import com.fabioluisaf.abastecimentos.carros.exception.CarroNaoEncontradoException;
import com.fabioluisaf.abastecimentos.carros.exception.TanqueMenorQueAbastecimentoException;
import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.abastecimentos.carros.repository.CarroRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CarroServiceTest {

  private static final UUID ID = UUID.randomUUID();

  private CarroRepository repository;
  private AbastecimentoRepository abastecimentoRepository;
  private CarroService service;

  @BeforeEach
  void configurar() {
    repository = mock(CarroRepository.class);
    abastecimentoRepository = mock(AbastecimentoRepository.class);
    service = new CarroService(repository, abastecimentoRepository);

    when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
  }

  @Test
  void criaComONomeSemEspacos() {
    final var carro = service.criar(corpo("  Celta  ", "54"));

    assertEquals("Celta", carro.getNome());
    assertEquals(new BigDecimal("54"), carro.getCapacidadeTanque());
    assertEquals(new BigDecimal("0.4777"), carro.getAlcoolInicial());
  }

  @Test
  void atualizaOsDados() {
    when(repository.findById(ID)).thenReturn(Optional.of(new Carro(corpo("Celta", "54").dados())));

    final var carro = service.atualizar(ID, corpo("Celta 2010", "50"));

    assertEquals("Celta 2010", carro.getNome());
    assertEquals(new BigDecimal("50"), carro.getCapacidadeTanque());
  }

  @Test
  void recusaTanqueMenorQueUmAbastecimentoJaFeito() {
    final var carro = new Carro(corpo("Celta", "54").dados());

    when(repository.findById(ID)).thenReturn(Optional.of(carro));
    when(abastecimentoRepository.existeAcimaDe(ID, new BigDecimal("30"))).thenReturn(true);

    assertThrows(
        TanqueMenorQueAbastecimentoException.class,
        () -> service.atualizar(ID, corpo("Celta", "30")));
    assertEquals(new BigDecimal("54"), carro.getCapacidadeTanque());
    verify(repository, never()).save(any());
  }

  @Test
  void naoEncontraCarroInexistente() {
    when(repository.findById(ID)).thenReturn(Optional.empty());

    assertThrows(CarroNaoEncontradoException.class, () -> service.buscar(ID));
    assertThrows(CarroNaoEncontradoException.class, () -> service.excluir(ID));
  }

  private static SalvarCarroBody corpo(String nome, String capacidade) {
    return new SalvarCarroBody(nome, new BigDecimal(capacidade), new BigDecimal("0.4777"));
  }
}
