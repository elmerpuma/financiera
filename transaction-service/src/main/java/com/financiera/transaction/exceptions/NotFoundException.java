package com.financiera.transaction.exceptions;

public class NotFoundException extends RuntimeException {
  public NotFoundException(String msg) { super(msg); }
}