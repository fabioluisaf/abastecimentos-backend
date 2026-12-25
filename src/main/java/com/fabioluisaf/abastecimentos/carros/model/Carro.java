package com.fabioluisaf.abastecimentos.carros.model;

import com.fabioluisaf.starter.persistencia.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "carros")
@Getter
@NoArgsConstructor
public class Carro extends EntidadeBase {

  @Column(nullable = false, length = 100)
  private String nome;

  @Column(name = "capacidade_tanque", nullable = false, precision = 6, scale = 3)
  private BigDecimal capacidadeTanque;

  @Column(name = "alcool_inicial", nullable = false, precision = 5, scale = 4)
  private BigDecimal alcoolInicial;

  public Carro(DadosCarro dados) {
    alterar(dados);
  }

  public void alterar(DadosCarro dados) {
    nome = dados.nome();
    capacidadeTanque = dados.capacidadeTanque();
    alcoolInicial = dados.alcoolInicial();
  }

  public boolean comporta(BigDecimal litros) {
    return litros.compareTo(capacidadeTanque) <= 0;
  }
}
