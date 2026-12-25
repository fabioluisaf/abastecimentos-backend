package com.fabioluisaf.abastecimentos.carros.service;

import com.fabioluisaf.abastecimentos.abastecimentos.repository.AbastecimentoRepository;
import com.fabioluisaf.abastecimentos.carros.dto.SalvarCarroBody;
import com.fabioluisaf.abastecimentos.carros.exception.CarroNaoEncontradoException;
import com.fabioluisaf.abastecimentos.carros.exception.TanqueMenorQueAbastecimentoException;
import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.abastecimentos.carros.repository.CarroRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CarroService {

  private final CarroRepository repository;
  private final AbastecimentoRepository abastecimentoRepository;

  public List<Carro> listar() {
    return repository.findAllByOrderByNome();
  }

  public Carro buscar(UUID id) {
    return repository.findById(id).orElseThrow(CarroNaoEncontradoException::new);
  }

  @Transactional
  public Carro criar(SalvarCarroBody request) {
    return repository.save(new Carro(request.dados()));
  }

  @Transactional
  public Carro atualizar(UUID id, SalvarCarroBody request) {
    final var carro = buscar(id);

    if (abastecimentoRepository.existeAcimaDe(id, request.capacidadeTanque())) {
      throw new TanqueMenorQueAbastecimentoException();
    }

    carro.alterar(request.dados());

    return repository.save(carro);
  }

  @Transactional
  public void excluir(UUID id) {
    repository.delete(buscar(id));
  }
}
