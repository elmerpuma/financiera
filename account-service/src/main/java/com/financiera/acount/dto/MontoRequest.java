package com.financiera.acount.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class MontoRequest {
    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal monto;

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
}