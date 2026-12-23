package com.tomato.exceptions;

public class AccessDeniedException extends RuntimeException{
    public AccessDeniedException(String message){
        super(message);
    }

    public AccessDeniedException(){
        super("you don't have access in this resource");
    }
}
