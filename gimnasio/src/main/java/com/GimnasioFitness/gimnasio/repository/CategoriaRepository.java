package com.GimnasioFitness.gimnasio.repository;

import com.GimnasioFitness.gimnasio.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
}