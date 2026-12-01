package com.example.rooSemProblemas.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.rooSemProblemas.models.RedefinicaoSenha;

@Repository
public interface RedefinicaoSenhaRepository extends JpaRepository<RedefinicaoSenha, Long> {
    Optional<RedefinicaoSenha> findTopByEmailAndUsadoFalseOrderByIdDesc(String email);
}