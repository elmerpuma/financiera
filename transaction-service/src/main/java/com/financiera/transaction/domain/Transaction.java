package com.financiera.transaction.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private TransactionType tipo;

  @Column(nullable = false)
  private BigDecimal monto;

  @Column(nullable = false)
  private BigDecimal comision;

  @Column(nullable = false)
  private Instant fechaHora;

  @Column(name = "cuenta_origen_id")
  private Long cuentaOrigenId;

  @Column(name = "cuenta_destino_id")
  private Long cuentaDestinoId;

  @Column(name = "usuario_id")
  private String usuarioId;
}