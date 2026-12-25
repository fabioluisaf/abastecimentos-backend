package com.fabioluisaf.abastecimentos.carros.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class CarroNaoEncontradoException extends NegocioException {

  public CarroNaoEncontradoException() {
    super(HttpStatus.NOT_FOUND, "CARRO_NAO_ENCONTRADO");
  }
}
