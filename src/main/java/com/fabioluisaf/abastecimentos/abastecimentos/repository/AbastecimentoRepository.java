package com.fabioluisaf.abastecimentos.abastecimentos.repository;

import com.fabioluisaf.abastecimentos.abastecimentos.model.Abastecimento;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AbastecimentoRepository extends JpaRepository<Abastecimento, UUID> {

  List<Abastecimento> findAllByCarroIdOrderByDataDescKmTotalDesc(UUID carroId);

  Optional<Abastecimento> findByIdAndCarroId(UUID id, UUID carroId);

  @Query(
      """
      select count(a) > 0
      from Abastecimento a
      where a.carro.id = :carroId and a.litrosGasolina + a.litrosAlcool > :litros
      """)
  boolean existeAcimaDe(UUID carroId, BigDecimal litros);
}
