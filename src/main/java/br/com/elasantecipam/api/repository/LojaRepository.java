package br.com.elasantecipam.api.repository;

import br.com.elasantecipam.api.model.Loja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LojaRepository extends JpaRepository<Loja, Long> {

    Optional<Loja> findByUsuarioId(Long usuarioId); // Garante 1 loja por usuário e localiza a loja do lojista logada

    Optional<Loja> findByCnpj(String cnpj); // garante um cnpj unico e que duas lojas não tenham a mesma conta

    boolean existsByCnpj(String cnpj);

    boolean existsByUsuarioId(Long usuarioId);

    boolean existsByConta(String conta);
}
