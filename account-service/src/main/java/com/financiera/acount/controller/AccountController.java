package com.financiera.acount.controller;

import com.financiera.acount.dto.AccountDto;
import com.financiera.acount.dto.MontoRequest;
import com.financiera.acount.dto.AccountCreateRequest;
import com.financiera.acount.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/v1")

@Tag(name = "Cuentas", description = "Operaciones sobre cuentas")
public class AccountController {
    private final AccountService service;
    public AccountController(AccountService service) { this.service = service; }

    @GetMapping("/cuentas")
    @Operation(summary = "Listar cuentas")
    public ResponseEntity<List<AccountDto>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/cuentas/{id}")
    @Operation(summary = "Detalle de cuenta")
    public ResponseEntity<AccountDto> detalle(@PathVariable Long id) {
        return ResponseEntity.ok(service.BuscarCuentaporId(id));
    }

    @PostMapping("/cuentas/{id}/depositar")
    @Operation(summary = "Depositar en cuenta")
    public ResponseEntity<AccountDto> depositar(@PathVariable Long id, @RequestBody @Valid MontoRequest montoRequest, @RequestHeader(name = "X-User-Id", required = false) String userId) {
        return ResponseEntity.ok(service.depositar(id, montoRequest.getMonto(), userId));
    }

    @PostMapping("/cuentas/{id}/retirar")
    @Operation(summary = "Retirar de cuenta")
    public ResponseEntity<AccountDto> retirar(@PathVariable Long id, @RequestBody @Valid MontoRequest req, @RequestHeader(name = "X-User-Id", required = false) String userId) {
        return ResponseEntity.ok(service.retirar(id, req.getMonto(), userId));
    }

    @PostMapping("/cuentas")
    @Operation(summary = "Crear cuenta")
    public ResponseEntity<AccountDto> crear(@RequestBody @Valid AccountCreateRequest req, @RequestHeader(name = "X-User-Id", required = false) String userId) {
        return new ResponseEntity<>(service.CrearCuenta(req, userId), HttpStatus.CREATED);
    }
}