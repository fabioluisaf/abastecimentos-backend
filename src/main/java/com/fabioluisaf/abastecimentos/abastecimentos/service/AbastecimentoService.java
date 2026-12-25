package com.fabioluisaf.abastecimentos.abastecimentos.service;

import com.fabioluisaf.abastecimentos.abastecimentos.dto.SalvarAbastecimentoBody;
import com.fabioluisaf.abastecimentos.abastecimentos.exception.AbastecimentoInvalidoException;
import com.fabioluisaf.abastecimentos.abastecimentos.exception.AbastecimentoNaoEncontradoException;
import com.fabioluisaf.abastecimentos.abastecimentos.model.Abastecimento;
import com.fabioluisaf.abastecimentos.abastecimentos.model.AbastecimentoCalculado;
import com.fabioluisaf.abastecimentos.abastecimentos.model.HistoricoAbastecimentos;
import com.fabioluisaf.abastecimentos.abastecimentos.repository.AbastecimentoRepository;
import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.abastecimentos.carros.service.CarroService;
import com.fabioluisaf.abastecimentos.misturas.model.Misturas;
import com.fabioluisaf.abastecimentos.misturas.repository.MisturaGasolinaRepository;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AbastecimentoService {

  private final AbastecimentoRepository repository;
  private final MisturaGasolinaRepository misturaRepository;
  private final CarroService carroService;

  public List<AbastecimentoCalculado> listar(UUID carroId) {
    final var carro = carroService.buscar(carroId);

    return calcular(carro, repository.findAllByCarroId(carroId)).reversed();
  }

  @Transactional
  public AbastecimentoCalculado criar(UUID carroId, SalvarAbastecimentoBody request) {
    final var carro = carroService.buscar(carroId);
    final var abastecimento = new Abastecimento(carro, request.dados());
    final var outros = repository.findAllByCarroId(carroId);

    return salvar(carro, abastecimento, outros);
  }

  @Transactional
  public AbastecimentoCalculado atualizar(UUID carroId, UUID id, SalvarAbastecimentoBody request) {
    final var abastecimento = exigir(carroId, id);
    final var outros =
        repository.findAllByCarroId(carroId).stream()
            .filter(outro -> outro != abastecimento)
            .toList();

    abastecimento.alterar(request.dados());

    return salvar(abastecimento.getCarro(), abastecimento, outros);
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

  private AbastecimentoCalculado salvar(
      Carro carro, Abastecimento abastecimento, List<Abastecimento> outros) {

    if (outros.stream().anyMatch(abastecimento::foraDeOrdemCom)) {
      throw AbastecimentoInvalidoException.kmForaDeOrdem();
    }

    final var salvo = repository.save(abastecimento);
    final var todos = Stream.concat(outros.stream(), Stream.of(salvo)).toList();

    return calcular(carro, todos).stream()
        .filter(calculado -> calculado.abastecimento() == salvo)
        .findFirst()
        .orElseThrow();
  }

  private List<AbastecimentoCalculado> calcular(Carro carro, List<Abastecimento> abastecimentos) {
    final var misturas = new Misturas(misturaRepository.findAll());

    return new HistoricoAbastecimentos(carro, misturas).calcular(abastecimentos);
  }
}
