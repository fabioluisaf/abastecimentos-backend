package com.fabioluisaf.abastecimentos.carros.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class TanqueMenorQueAbastecimentoException extends NegocioException {

  public TanqueMenorQueAbastecimentoException() {
    super(HttpStatus.BAD_REQUEST, "TANQUE_MENOR_QUE_ABASTECIMENTO");
  }
}
