package com.example.rooSemProblemas.controller;

import java.util.List;

import com.example.rooSemProblemas.DTO.RecuperarSenhaDTO;
import com.example.rooSemProblemas.service.SenhaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.rooSemProblemas.DTO.LoginDTO; // Crie esta DTO se ainda não tiver
import com.example.rooSemProblemas.DTO.UsuarioDTO;
import com.example.rooSemProblemas.models.Usuario;
import com.example.rooSemProblemas.service.UsuarioService;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/usuarios")
public class UsuarioController {

  @Autowired
  private UsuarioService usuarioService;

    @Autowired
  private SenhaService senhaService;

  @GetMapping("/listar")
  public List<Usuario> Listar() {
    return usuarioService.listar();
  }

  @PostMapping("/cadastrar")
  public UsuarioDTO insert(@RequestBody UsuarioDTO dto) {
    System.out.println("Novo Cadastro:" + dto);
    return usuarioService.insert(dto);
  }

  // ADICIONE ESTE MÉTODO ABAIXO
  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginDTO dto) {
    try {
      var response = usuarioService.login(dto);
      return ResponseEntity.ok(response);
    } catch (RuntimeException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
    }
  }
    @PostMapping("/esqueci-senha")
  public ResponseEntity<?> esqueciSenha(@RequestBody RecuperarSenhaDTO dto) {
    senhaService.solicitarCodigo(dto.getEmail());
    return ResponseEntity.ok("Se o e-mail estiver cadastrado, você receberá um código.");
  }

  @PostMapping("/validar-codigo")
  public ResponseEntity<?> validarCodigo(@RequestBody RecuperarSenhaDTO dto) {
    if (senhaService.codigoValido(dto.getEmail(), dto.getCodigo())) {
      return ResponseEntity.ok("Código válido.");
    }
    return ResponseEntity.badRequest().body("Código inválido ou expirado.");
  }

  @PostMapping("/redefinir-senha")
  public ResponseEntity<?> redefinirSenha(@RequestBody RecuperarSenhaDTO dto) {
    try {
      senhaService.redefinirSenha(dto.getEmail(), dto.getCodigo(), dto.getNovaSenha());
      return ResponseEntity.ok("Senha alterada com sucesso.");
    } catch (RuntimeException e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }
}