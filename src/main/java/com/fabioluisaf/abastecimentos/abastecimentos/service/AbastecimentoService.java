package com.fabioluisaf.abastecimentos.abastecimentos.service;

import com.fabioluisaf.abastecimentos.abastecimentos.dto.SalvarAbastecimentoBody;
import com.fabioluisaf.abastecimentos.abastecimentos.exception.AbastecimentoInvalidoException;
import com.fabioluisaf.abastecimentos.abastecimentos.exception.AbastecimentoNaoEncontradoException;
import com.fabioluisaf.abastecimentos.abastecimentos.model.Abastecimento;
import com.fabioluisaf.abastecimentos.abastecimentos.repository.AbastecimentoRepository;
import com.fabioluisaf.abastecimentos.carros.service.CarroService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AbastecimentoService {

  private final AbastecimentoRepository repository;
  private final CarroService carroService;

  public List<Abastecimento> listar(UUID carroId) {
    carroService.buscar(carroId);

    return repository.findAllByCarroIdOrderByDataDescKmTotalDesc(carroId);
  }

  @Transactional
  public Abastecimento criar(UUID carroId, SalvarAbastecimentoBody request) {
    final var abastecimento = new Abastecimento(carroService.buscar(carroId), request.dados());

    exigirOrdem(abastecimento, outrosDoCarro(carroId, abastecimento));

    return repository.save(abastecimento);
  }

  @Transactional
  public Abastecimento atualizar(UUID carroId, UUID id, SalvarAbastecimentoBody request) {
    final var abastecimento = exigir(carroId, id);
    final var outros = outrosDoCarro(carroId, abastecimento);

    abastecimento.alterar(request.dados());
    exigirOrdem(abastecimento, outros);

    return repository.save(abastecimento);
  }

  @Transactional
  public void excluir(UUID carroId, UUID id) {
    repository.delete(exigir(carroId, id));
  }

  private Abastecimento exigir(UUID carroId, UUID id) {
    return repository
        .findByIdAndCarroId(id, carroId)
        .orElseThrow(AbastecimentoNaoEncontradoException::new);
  }

  private void exigirOrdem(Abastecimento abastecimento, List<Abastecimento> outros) {
    if (outros.stream().anyMatch(abastecimento::foraDeOrdemCom)) {
      throw AbastecimentoInvalidoException.kmForaDeOrdem();
    }
  }

  private List<Abastecimento> outrosDoCarro(UUID carroId, Abastecimento abastecimento) {
    return repository.findAllByCarroIdOrderByDataDescKmTotalDesc(carroId).stream()
        .filter(outro -> outro != abastecimento)
        .toList();
  }
}
