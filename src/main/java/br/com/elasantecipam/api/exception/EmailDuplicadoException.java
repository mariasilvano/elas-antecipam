package br.com.elasantecipam.api.exception;

public class EmailDuplicadoException extends RegraNegocioException {

    public EmailDuplicadoException() {
        super("E-mail já cadastrado no sistema.");
    }
}
