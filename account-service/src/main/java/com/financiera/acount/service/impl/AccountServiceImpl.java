package com.financiera.acount.service.impl;

import com.financiera.acount.domain.Account;
import com.financiera.acount.domain.AccountType;
import com.financiera.acount.domain.AccountAudit;
import com.financiera.acount.domain.AccountAction;
import com.financiera.acount.dto.AccountDto;
import com.financiera.acount.dto.AccountCreateRequest;
import com.financiera.acount.repo.AccountRepository;
import com.financiera.acount.repo.AccountAuditRepository;
import com.financiera.acount.exceptions.BusinessException;
import com.financiera.acount.exceptions.NotFoundException;
import com.financiera.acount.service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class AccountServiceImpl implements AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);
    private final AccountRepository accounts;
    private final AccountAuditRepository audits;

    public AccountServiceImpl(AccountRepository accounts, AccountAuditRepository audits) {
        this.accounts = accounts;
        this.audits = audits;
    }

    @Override
    public List<AccountDto> listar() {
        return accounts.findAll().stream()
                .map(cuenta -> new AccountDto(cuenta.getId(), cuenta.getTitular(), cuenta.getSaldo(), cuenta.getTipoCuenta()))
                .toList();
    }

    @Override
    public AccountDto BuscarCuentaporId(Long id) {
        Account cuenta = accounts.findById(id).orElseThrow(() -> new NotFoundException("Cuenta no encontrada"));
        return new AccountDto(cuenta.getId(), cuenta.getTitular(), cuenta.getSaldo(), cuenta.getTipoCuenta());
    }

    @Override
    @Transactional
    public AccountDto depositar(Long id, BigDecimal monto, String userId) {
        BigDecimal validMonto = validarMonto(monto);
        Account cuenta = getAccount(id);
        BigDecimal saldoActual = Optional.ofNullable(cuenta.getSaldo()).orElse(BigDecimal.ZERO);
        cuenta.setSaldo(saldoActual.add(validMonto).setScale(2, RoundingMode.HALF_UP));
        accounts.save(cuenta);
        log.info("Depósito de {} en cuenta {} por usuario {}", validMonto, id, userId);
        audits.save(new AccountAudit(null, id, AccountAction.DEPOSITO, validMonto.setScale(2, RoundingMode.HALF_UP), java.time.Instant.now(), userId));
        return BuscarCuentaporId(id);
    }

    @Override
    @Transactional
    public AccountDto retirar(Long id, BigDecimal monto, String userId) {
        BigDecimal validMonto = validarMonto(monto);
        // Obtener cuenta
        Account cuenta = getAccount(id);
        // Verificar saldo suficiente
        BigDecimal saldoActual = Optional.ofNullable(cuenta.getSaldo()).orElse(BigDecimal.ZERO);
        if (saldoActual.compareTo(validMonto) < 0) {
            throw new BusinessException("Saldo insuficiente");// si el saldo es menor al monto a retirar
        }
        if (cuenta.getTipoCuenta() == AccountType.ESTANDAR) {
            BigDecimal post = saldoActual.subtract(validMonto);
            if (post.compareTo(new BigDecimal("100.00")) < 0) {
                throw new BusinessException("Operación rechazada: saldo mínimo 100");
            }
        }
        cuenta.setSaldo(saldoActual.subtract(validMonto).setScale(2, RoundingMode.HALF_UP));// restar monto
        accounts.save(cuenta);
        log.info("Retiro de {} en cuenta {} por usuario {}", validMonto, id, userId);
        audits.save(new AccountAudit(null, id, AccountAction.RETIRO, validMonto.setScale(2, RoundingMode.HALF_UP), java.time.Instant.now(), userId));
        return BuscarCuentaporId(id);
    }
// metodo para validar monto
    private BigDecimal validarMonto(BigDecimal monto) {
        return Optional.ofNullable(monto)
                .filter(m -> m.compareTo(new BigDecimal("0.01")) >= 0)
                .orElseThrow(() -> new BusinessException("Monto inválido"));
    }
// metodo para obtener cuenta por id
    private Account getAccount(Long id) {
        return accounts.findById(id).orElseThrow(() -> new NotFoundException("Cuenta no encontrada"));
    }

    @Override
    @Transactional
    public AccountDto CrearCuenta(AccountCreateRequest cuenta, String userId) {
        if (cuenta == null) throw new BusinessException("Solicitud inválida");
        BigDecimal saldoInicial = Optional.ofNullable(cuenta.getSaldo()).orElse(BigDecimal.ZERO);
        if (cuenta.getTipoCuenta() == AccountType.ESTANDAR && saldoInicial.compareTo(new BigDecimal("100.00")) < 0) {
            throw new BusinessException("Saldo inicial mínimo 100 para CuentaEstandar");
        }
        Account  cuentaNueva = new Account();
        cuentaNueva.setTitular(cuenta.getTitular());
        cuentaNueva.setSaldo(saldoInicial.setScale(2, RoundingMode.HALF_UP));
        cuentaNueva.setTipoCuenta(cuenta.getTipoCuenta());
        Account guardada = accounts.save(cuentaNueva);
        log.info("Creación de cuenta {} por usuario {}", guardada.getId(), userId);
        audits.save(new AccountAudit(null, guardada.getId(), AccountAction.CREAR, saldoInicial.setScale(2, RoundingMode.HALF_UP), java.time.Instant.now(), userId));
        return new AccountDto(guardada.getId(), guardada.getTitular(), guardada.getSaldo(), guardada.getTipoCuenta());
    }
}