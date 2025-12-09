package com.financiera.transaction.dto;

import com.financiera.transaction.domain.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {
  private Long id;
  private TransactionType tipo;
  private BigDecimal monto;
  private BigDecimal comision;
  private Instant fechaHora;
  private Long cuentaOrigenId;
  private Long cuentaDestinoId;
  private String usuarioId;

 /* public TransactionDto(Long id, TransactionType tipo, BigDecimal monto, BigDecimal comision,
                        Instant fechaHora, Long cuentaOrigenId, Long cuentaDestinoId) {
    this.id = id; this.tipo = tipo; this.monto = monto; this.comision = comision;
    this.fechaHora = fechaHora; this.cuentaOrigenId = cuentaOrigenId; this.cuentaDestinoId = cuentaDestinoId;
  }

  public Long getId() { return id; }
  public TransactionType getTipo() { return tipo; }
  public BigDecimal getMonto() { return monto; }
  public BigDecimal getComision() { return comision; }
  public Instant getFechaHora() { return fechaHora; }
  public Long getCuentaOrigenId() { return cuentaOrigenId; }
  public Long getCuentaDestinoId() { return cuentaDestinoId; }*/
}