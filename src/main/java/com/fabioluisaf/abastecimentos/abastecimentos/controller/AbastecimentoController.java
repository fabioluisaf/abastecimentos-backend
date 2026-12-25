package com.fabioluisaf.abastecimentos.abastecimentos.controller;

import com.fabioluisaf.abastecimentos.abastecimentos.dto.AbastecimentoResponse;
import com.fabioluisaf.abastecimentos.abastecimentos.dto.SalvarAbastecimentoBody;
import com.fabioluisaf.abastecimentos.abastecimentos.service.AbastecimentoService;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/carros/{carroId}/abastecimentos")
@RequiredArgsConstructor
public class AbastecimentoController {

  private final AbastecimentoService service;
  private final ApiResponsePresenter presenter;

  @GetMapping
  public ApiResponse<List<AbastecimentoResponse>> listar(@PathVariable UUID carroId) {
    return presenter.apresentar(
        service.listar(carroId).stream().map(AbastecimentoResponse::from).toList());
  }

  @PostMapping
  public ResponseEntity<ApiResponse<AbastecimentoResponse>> criar(
      @PathVariable UUID carroId, @Valid @RequestBody SalvarAbastecimentoBody request) {
    final var calculado = service.criar(carroId, request);

    return presenter.apresentarCriado(
        calculado.abastecimento().getId(), AbastecimentoResponse.from(calculado));
  }

  @PutMapping("/{id}")
  public ApiResponse<AbastecimentoResponse> atualizar(
      @PathVariable UUID carroId,
      @PathVariable UUID id,
      @Valid @RequestBody SalvarAbastecimentoBody request) {
    return presenter.apresentar(
        AbastecimentoResponse.from(service.atualizar(carroId, id, request)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable UUID carroId, @PathVariable UUID id) {
    service.excluir(carroId, id);

    return ResponseEntity.noContent().build();
  }
}
