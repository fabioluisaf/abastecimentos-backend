package com.fabioluisaf.abastecimentos.abastecimentos.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class AbastecimentoInvalidoException extends NegocioException {

  private AbastecimentoInvalidoException(String codigo) {
    super(HttpStatus.BAD_REQUEST, codigo);
  }

  public static AbastecimentoInvalidoException semCombustivel() {
    return new AbastecimentoInvalidoException("ABASTECIMENTO_SEM_COMBUSTIVEL");
  }

  public static AbastecimentoInvalidoException semPreco() {
    return new AbastecimentoInvalidoException("PRECO_OBRIGATORIO");
  }

  public static AbastecimentoInvalidoException acimaDoTanque() {
    return new AbastecimentoInvalidoException("LITROS_ACIMA_DO_TANQUE");
  }

  public static AbastecimentoInvalidoException kmForaDeOrdem() {
    return new AbastecimentoInvalidoException("KM_FORA_DE_ORDEM");
  }
}
