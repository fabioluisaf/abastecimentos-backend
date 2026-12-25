package com.fabioluisaf.abastecimentos.abastecimentos.model;

import com.fabioluisaf.abastecimentos.abastecimentos.exception.AbastecimentoInvalidoException;
import com.fabioluisaf.abastecimentos.carros.model.Carro;
import com.fabioluisaf.starter.persistencia.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "abastecimentos")
@Getter
@NoArgsConstructor
public class Abastecimento extends EntidadeBase {

  public static final Comparator<Abastecimento> CRONOLOGICA =
      Comparator.comparing(Abastecimento::getData).thenComparing(Abastecimento::getKmTotal);

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "carro_id", nullable = false, updatable = false)
  private Carro carro;

  @Column(nullable = false)
  private LocalDate data;

  @Column(name = "km_total", nullable = false)
  private int kmTotal;

  @Column(name = "preco_gasolina", nullable = false, precision = 6, scale = 3)
  private BigDecimal precoGasolina;

  @Column(name = "litros_gasolina", nullable = false, precision = 6, scale = 3)
  private BigDecimal litrosGasolina;

  @Column(name = "preco_alcool", nullable = false, precision = 6, scale = 3)
  private BigDecimal precoAlcool;

  @Column(name = "litros_alcool", nullable = false, precision = 6, scale = 3)
  private BigDecimal litrosAlcool;

  public Abastecimento(Carro carro, DadosAbastecimento dados) {
    this.carro = carro;

    alterar(dados);
  }

  public void alterar(DadosAbastecimento dados) {
    validar(dados);

    data = dados.data();
    kmTotal = dados.kmTotal();
    precoGasolina = dados.gasolina().preco();
    litrosGasolina = dados.gasolina().litros();
    precoAlcool = dados.alcool().preco();
    litrosAlcool = dados.alcool().litros();
  }

  public BigDecimal litros() {
    return litrosGasolina.add(litrosAlcool);
  }

  public BigDecimal totalPago() {
    return precoGasolina.multiply(litrosGasolina).add(precoAlcool.multiply(litrosAlcool));
  }

  public boolean foraDeOrdemCom(Abastecimento outro) {
    final var ordemDasDatas = Integer.signum(data.compareTo(outro.data));
    final var ordemDosKms = Integer.compare(kmTotal, outro.kmTotal);

    return ordemDosKms == 0 || (ordemDasDatas != 0 && ordemDasDatas != ordemDosKms);
  }

  private void validar(DadosAbastecimento dados) {
    if (dados.litros().signum() == 0) {
      throw AbastecimentoInvalidoException.semCombustivel();
    }

    if (dados.gasolina().semPreco() || dados.alcool().semPreco()) {
      throw AbastecimentoInvalidoException.semPreco();
    }

    if (!carro.comporta(dados.litros())) {
      throw AbastecimentoInvalidoException.acimaDoTanque();
    }
  }
}
