package com.fabioluisaf.abastecimentos.misturas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "misturas_gasolina")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MisturaGasolina {

  @Id
  @Column(name = "vigente_desde")
  private LocalDate vigenteDesde;

  @Column(name = "fracao_alcool", nullable = false, precision = 4, scale = 3)
  private BigDecimal fracaoAlcool;

  public boolean valeEm(LocalDate data) {
    return !vigenteDesde.isAfter(data);
  }
}
