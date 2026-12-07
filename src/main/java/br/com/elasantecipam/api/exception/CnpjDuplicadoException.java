package br.com.elasantecipam.api.exception;

public class CnpjDuplicadoException extends RegraNegocioException {

    public CnpjDuplicadoException() {
        super("CNPJ já cadastrado.");
    }
}
