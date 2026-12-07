package br.com.elasantecipam.api.model.enums;

public enum StatusVenda {

    // vai definir o "status" da venda no momento quie for solicitar a antecipação
    DISPONIVEL, // a venda está pronta para ser solicitada
    EM_ANALISE, // aguardando decisão de um analista
    ANTECIPADA, // risco baixo(aprovacao é no momento da solicitação)
    RECUSADA // risco alto
}
