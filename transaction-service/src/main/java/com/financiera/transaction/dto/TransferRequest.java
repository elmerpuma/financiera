package com.financiera.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class TransferRequest {
  @NotNull
  private Long cuentaDestinoId;
  @NotNull
  @DecimalMin(value = "0.01")
  private BigDecimal monto;

  public Long getCuentaDestinoId() { return cuentaDestinoId; }
  public void setCuentaDestinoId(Long cuentaDestinoId) { this.cuentaDestinoId = cuentaDestinoId; }
  public BigDecimal getMonto() { return monto; }
  public void setMonto(BigDecimal monto) { this.monto = monto; }
}