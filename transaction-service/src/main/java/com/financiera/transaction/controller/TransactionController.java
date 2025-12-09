package com.financiera.transaction.controller;

import com.financiera.transaction.dto.*;
import com.financiera.transaction.service.impl.TransactionServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Transacciones", description = "Operaciones financieras")
public class TransactionController {
  private final TransactionServiceImpl service;
  public TransactionController(TransactionServiceImpl service) { this.service = service; }

  @GetMapping("/cuentas")
  @Operation(summary = "Listar cuentas")
  public ResponseEntity<List<AccountDto>> listar() { return ResponseEntity.ok(service.listarCuentas()); }

  @GetMapping("/cuentas/{id}")
  @Operation(summary = "Detalle de cuenta (con historial)")
  public ResponseEntity<AccountDetailDto> detalle(@PathVariable Long id) { return ResponseEntity.ok(service.detalleCuenta(id)); }

  @PostMapping("/cuentas/{id}/depositar")
  @Operation(summary = "Depositar")
  public ResponseEntity<AccountDetailDto> depositar(@PathVariable Long id, @RequestBody @Valid MontoRequest req, @RequestHeader(name = "X-User-Id", required = false) String userId) {
    return ResponseEntity.ok(service.depositar(id, req.getMonto(), userId));
  }

  @PostMapping("/cuentas/{id}/retirar")
  @Operation(summary = "Retirar")
  public ResponseEntity<AccountDetailDto> retirar(@PathVariable Long id, @RequestBody @Valid MontoRequest req, @RequestHeader(name = "X-User-Id", required = false) String userId) {
    return ResponseEntity.ok(service.retirar(id, req.getMonto(), userId));
  }

  @PostMapping("/cuentas/{id}/transferir")
  @Operation(summary = "Transferir")
  public ResponseEntity<AccountDetailDto> transferir(@PathVariable Long id, @RequestBody @Valid TransferRequest req, @RequestHeader(name = "X-User-Id", required = false) String userId) {
    return ResponseEntity.ok(service.transferir(id, req.getCuentaDestinoId(), req.getMonto(), userId));
  }
}