package br.com.elasantecipam.api.repository;

import br.com.elasantecipam.api.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email); // email unico

    boolean existsByEmail(String email);
}
