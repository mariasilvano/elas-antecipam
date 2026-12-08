package br.com.elasantecipam.api.exception;

public class ContaDuplicadaException extends RegraNegocioException {

    public ContaDuplicadaException() {
        super("Número de conta já está em uso.");
    }
}
