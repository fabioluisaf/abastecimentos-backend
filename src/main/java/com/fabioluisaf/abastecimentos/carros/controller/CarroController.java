package com.fabioluisaf.abastecimentos.carros.controller;

import com.fabioluisaf.abastecimentos.carros.dto.CarroResponse;
import com.fabioluisaf.abastecimentos.carros.dto.SalvarCarroBody;
import com.fabioluisaf.abastecimentos.carros.service.CarroService;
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
@RequestMapping("/carros")
@RequiredArgsConstructor
public class CarroController {

  private final CarroService service;
  private final ApiResponsePresenter presenter;

  @GetMapping
  public ApiResponse<List<CarroResponse>> listar() {
    return presenter.apresentar(service.listar().stream().map(CarroResponse::from).toList());
  }

  @GetMapping("/{id}")
  public ApiResponse<CarroResponse> buscar(@PathVariable UUID id) {
    return presenter.apresentar(CarroResponse.from(service.buscar(id)));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<CarroResponse>> criar(
      @Valid @RequestBody SalvarCarroBody request) {
    final var carro = service.criar(request);

    return presenter.apresentarCriado(carro.getId(), CarroResponse.from(carro));
  }

  @PutMapping("/{id}")
  public ApiResponse<CarroResponse> atualizar(
      @PathVariable UUID id, @Valid @RequestBody SalvarCarroBody request) {
    return presenter.apresentar(CarroResponse.from(service.atualizar(id, request)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable UUID id) {
    service.excluir(id);

    return ResponseEntity.noContent().build();
  }
}
