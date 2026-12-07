package br.com.elasantecipam.api.repository;

import br.com.elasantecipam.api.model.Antecipacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AntecipacaoRepository extends JpaRepository<Antecipacao, Long> {

    List<Antecipacao> findByLojaIdOrderByDataDesc(Long lojaId); // histórico de antecipações da loja da mais recente para a mais antiga.
}
