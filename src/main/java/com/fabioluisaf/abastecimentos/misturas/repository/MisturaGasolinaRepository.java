package com.fabioluisaf.abastecimentos.misturas.repository;

import com.fabioluisaf.abastecimentos.misturas.model.MisturaGasolina;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MisturaGasolinaRepository extends JpaRepository<MisturaGasolina, LocalDate> {}
