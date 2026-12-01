package com.example.rooSemProblemas.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.rooSemProblemas.models.RedefinicaoSenha;
import com.example.rooSemProblemas.models.Usuario;
import com.example.rooSemProblemas.repository.RedefinicaoSenhaRepository;
import com.example.rooSemProblemas.repository.UsuarioRepository;

@Service
public class SenhaService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RedefinicaoSenhaRepository redefinicaoRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String remetente;

    private final SecureRandom random = new SecureRandom();

    // Gera o código e envia por e-mail. Se o e-mail não existe, não faz nada (e não avisa quem pediu).
    public void solicitarCodigo(String email) {
        if (email == null || email.isBlank()) return;
        email = email.trim();

        if (usuarioRepository.findByEmail(email).isEmpty()) return;

        String codigo = String.format("%06d", random.nextInt(1_000_000));

        RedefinicaoSenha r = new RedefinicaoSenha();
        r.setEmail(email);
        r.setCodigo(codigo);
        r.setExpiraEm(LocalDateTime.now().plusMinutes(15));
        redefinicaoRepository.save(r);

        // Aparece no terminal do Back (útil para testar sem e-mail configurado)
        System.out.println("[RECUPERAR SENHA] Código para " + email + ": " + codigo);

        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(remetente);
            msg.setTo(email);
            msg.setSubject("RooSemProblemas - Código para redefinir sua senha");
            msg.setText("Seu código de verificação é: " + codigo
                    + "\n\nEle vale por 15 minutos. Se você não pediu, ignore este e-mail.");
            mailSender.send(msg);
        } catch (Exception e) {
            System.out.println("[RECUPERAR SENHA] Falha ao enviar e-mail: " + e.getMessage());
        }
    }

    public boolean codigoValido(String email, String codigo) {
        return buscarValido(email, codigo).isPresent();
    }

    @Transactional
    public void redefinirSenha(String email, String codigo, String novaSenha) {
        if (novaSenha == null || novaSenha.length() < 6) {
            throw new RuntimeException("A senha precisa ter pelo menos 6 caracteres.");
        }

        RedefinicaoSenha r = buscarValido(email, codigo)
                .orElseThrow(() -> new RuntimeException("Código inválido ou expirado."));

        Usuario usuario = usuarioRepository.findByEmail(email.trim())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

        // Mesmo formato do cadastro e do login atuais (texto puro)
        usuario.setSenha_hash(novaSenha);
        usuarioRepository.save(usuario);

        r.setUsado(true);
        redefinicaoRepository.save(r);
    }

    private Optional<RedefinicaoSenha> buscarValido(String email, String codigo) {
        if (email == null || codigo == null) return Optional.empty();
        return redefinicaoRepository.findTopByEmailAndUsadoFalseOrderByIdDesc(email.trim())
                .filter(r -> r.getCodigo().equals(codigo.trim()))
                .filter(r -> r.getExpiraEm().isAfter(LocalDateTime.now()));
    }
}