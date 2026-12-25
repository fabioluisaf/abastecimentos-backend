package com.fabioluisaf.abastecimentos.carros.repository;

import com.fabioluisaf.abastecimentos.carros.model.Carro;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarroRepository extends JpaRepository<Carro, UUID> {

  List<Carro> findAllByOrderByNome();
}
