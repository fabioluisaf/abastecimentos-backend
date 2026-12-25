package com.fabioluisaf.abastecimentos.abastecimentos.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class AbastecimentoNaoEncontradoException extends NegocioException {

  public AbastecimentoNaoEncontradoException() {
    super(HttpStatus.NOT_FOUND, "ABASTECIMENTO_NAO_ENCONTRADO");
  }
}
