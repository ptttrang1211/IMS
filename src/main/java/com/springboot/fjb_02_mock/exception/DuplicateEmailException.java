package com.springboot.fjb_02_mock.exception;

public class DuplicateEmailException extends  RuntimeException{
    public DuplicateEmailException(String message){
        super(message);
    }
}
