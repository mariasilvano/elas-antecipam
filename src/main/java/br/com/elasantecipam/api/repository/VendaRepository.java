package br.com.elasantecipam.api.repository;

import br.com.elasantecipam.api.model.Venda;
import br.com.elasantecipam.api.model.enums.StatusVenda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VendaRepository extends JpaRepository<Venda, Long> {

    List<Venda> findTop5ByLojaIsNullOrderByIdAsc(); // vendas livres, para atribuir a uma loja nova

    List<Venda> findByLojaIdOrderByDataVendaDesc(Long lojaId); // lista todas as vendas da loja

    List<Venda> findByLojaIdAndStatus(Long lojaId, StatusVenda status); // lista vendas disponíveis para antecipação

    List<Venda> findByStatusOrderByDataVendaAsc(StatusVenda status); // fila do analista humano

    List<Venda> findByAntecipacaoId(Long antecipacaoId);   // lista as vendas agrupadas em uma antecipação

    Optional<Venda> findByIdAndLojaId(Long id, Long lojaId); // valida que uma loja só antecipe vendas que pertencem a ela mesmo
}
