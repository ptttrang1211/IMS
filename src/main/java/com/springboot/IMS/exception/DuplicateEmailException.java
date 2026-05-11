package com.springboot.IMS.exception;

public class DuplicateEmailException extends  RuntimeException{
    public DuplicateEmailException(String message){
        super(message);
    }
}
