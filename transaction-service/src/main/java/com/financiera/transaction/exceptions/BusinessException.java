package com.financiera.transaction.exceptions;

public class BusinessException extends RuntimeException {
  public BusinessException(String msg) { super(msg); }
}