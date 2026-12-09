package br.com.elasantecipam.api.exception;

import org.springframework.http.HttpStatus;

public class AssistenteIndisponivelException extends RuntimeException{

    private final HttpStatus status;

     public AssistenteIndisponivelException(String message, HttpStatus status){
         super(message);
         this.status = status;
     }
     public HttpStatus getStatus() {
         return status;
     }
}
