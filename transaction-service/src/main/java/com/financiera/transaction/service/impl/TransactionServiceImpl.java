package com.financiera.transaction.service.impl;

import com.financiera.transaction.domain.Transaction;
import com.financiera.transaction.domain.TransactionType;
import com.financiera.transaction.dto.*;
import com.financiera.transaction.client.AccountClient;
import com.financiera.transaction.exceptions.BusinessException;
import com.financiera.transaction.repository.TransactionRepository;
import com.financiera.transaction.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {
  private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);

  private static final BigDecimal MIN_SALDO_ESTANDAR = new BigDecimal("100.00");
  private static final BigDecimal COMISION_RETIRO_ESTANDAR = new BigDecimal("0.02");
  private static final BigDecimal COMISION_TRANSFER_ESTANDAR = new BigDecimal("0.01");

  private final TransactionRepository transactions;
  private final AccountClient accounts;

  public TransactionServiceImpl(TransactionRepository transactions, AccountClient accounts) {
    this.transactions = transactions; this.accounts = accounts;
  }

  public List<AccountDto> listarCuentas() { return accounts.listar(); }

  public AccountDetailDto detalleCuenta(Long id) {
    AccountDto a = accounts.detalle(id);
    var hist = transactions.findByCuentaOrigenIdOrCuentaDestinoIdOrderByFechaHoraDesc(id, id).stream()
      .map(t -> new TransactionDto(t.getId(), t.getTipo(), t.getMonto(), t.getComision(), t.getFechaHora(), t.getCuentaOrigenId(), t.getCuentaDestinoId(), t.getUsuarioId()))
      .toList();
    return new AccountDetailDto(a.getId(), a.getSaldo(), a.getTitular(), a.getTipoCuenta(), hist);
  }
  @Override
  @Transactional
  public AccountDetailDto depositar(Long id, BigDecimal monto, String userId) {
    validarMonto(monto);
    AccountDto a = accounts.detalle(id);
    accounts.depositar(id, monto, userId);
    registrar(TransactionType.DEPOSITO, monto, BigDecimal.ZERO, id, id, userId);
    log.info("Depósito {} en cuenta {}", monto, id);
    return detalleCuenta(id);
  }
    @Override
  @Transactional
  public AccountDetailDto retirar(Long id, BigDecimal monto, String userId) {
    validarMonto(monto);
    AccountDto a = accounts.detalle(id);
    BigDecimal comision = esEstandar(a) ? porcentaje(monto, COMISION_RETIRO_ESTANDAR) : BigDecimal.ZERO;
    BigDecimal totalDebito = monto.add(comision).setScale(2, RoundingMode.HALF_UP);
    validarSaldoMinimoPostDebito(a, totalDebito);
    accounts.retirar(id, totalDebito, userId);
    registrar(TransactionType.RETIRO, monto, comision, id, null, userId);
    log.info("Retiro {} en cuenta {} (comisión {})", monto, id, comision);
    return detalleCuenta(id);
  }
    @Override
  @Transactional
  public AccountDetailDto transferir(Long origenId, Long destinoId, BigDecimal monto, String userId) {
    if (origenId.equals(destinoId)) throw new BusinessException("La cuenta destino debe ser distinta");
    validarMonto(monto);
    AccountDto origen = accounts.detalle(origenId);
    AccountDto destino = accounts.detalle(destinoId);
    BigDecimal comision = esEstandar(origen) ? porcentaje(monto, COMISION_TRANSFER_ESTANDAR) : BigDecimal.ZERO;
    BigDecimal totalDebito = monto.add(comision).setScale(2, RoundingMode.HALF_UP);
    validarSaldoMinimoPostDebito(origen, totalDebito);
    accounts.retirar(origenId, totalDebito);
    accounts.depositar(destinoId, monto);
    registrar(TransactionType.TRANSFERENCIA, monto, comision, origenId, destinoId, userId);
    log.info("Transferencia {} de {} a {} (comisión {})", monto, origenId, destinoId, comision);
    return detalleCuenta(origenId);
  }



  private void registrar(TransactionType tipo, BigDecimal monto, BigDecimal comision, Long origenId, Long destinoId, String userId) {
    Transaction t = new Transaction(
      null,
      tipo,
      monto.setScale(2, RoundingMode.HALF_UP),
      comision.setScale(2, RoundingMode.HALF_UP),
      Instant.now(),
      origenId,
      destinoId,
      userId
    );
    transactions.save(t);
  }

  private void validarMonto(BigDecimal monto) {
    if (monto == null || monto.compareTo(new BigDecimal("0.01")) < 0) {
      throw new BusinessException("Monto inválido");
    }
  }

  private boolean esEstandar(AccountDto a) { return "ESTANDAR".equalsIgnoreCase(a.getTipoCuenta()); }

  private void validarSaldoMinimoPostDebito(AccountDto a, BigDecimal debito) {
    BigDecimal post = a.getSaldo().subtract(debito);
    if (esEstandar(a) && post.compareTo(MIN_SALDO_ESTANDAR) < 0) {
      throw new BusinessException("Operación rechazada: saldo mínimo 100");
    }
    if (post.compareTo(BigDecimal.ZERO) < 0) {
      throw new BusinessException("Saldo insuficiente");
    }
  }

  private BigDecimal porcentaje(BigDecimal base, BigDecimal pct) {
    return base.multiply(pct).setScale(2, RoundingMode.HALF_UP);
  }
}