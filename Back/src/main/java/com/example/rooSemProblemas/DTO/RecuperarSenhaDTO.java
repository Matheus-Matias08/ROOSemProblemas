package com.example.rooSemProblemas.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RecuperarSenhaDTO {
    private String email;
    private String codigo;
    private String novaSenha;
}