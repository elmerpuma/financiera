package com.financiera.transaction.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class AccountDetailDto {
  private Long id;
  private BigDecimal saldo;
  private String titular;
  private String tipoCuenta;
  private List<TransactionDto> historial;  // Lista de transacciones asociadas a la cuenta

 /* public AccountDetailDto(Long id, BigDecimal saldo, String titular, String tipoCuenta, List<TransactionDto> historial) {
    this.id = id; this.saldo = saldo; this.titular = titular; this.tipoCuenta = tipoCuenta; this.historial = historial;
  }

  public Long getId() { return id; }
  public BigDecimal getSaldo() { return saldo; }
  public String getTitular() { return titular; }
  public String getTipoCuenta() { return tipoCuenta; }
  public List<TransactionDto> getHistorial() { return historial; }*/
}