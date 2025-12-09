package com.financiera.transaction;

import com.financiera.transaction.dto.AccountDto;
import com.financiera.transaction.repository.TransactionRepository;
import com.financiera.transaction.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;

@SpringBootTest
class TransactionE2ETest {

  @Autowired
  private TransactionServiceImpl service;

  @Autowired
  private TransactionRepository transactions;

  @MockBean
  private com.financiera.transaction.client.AccountClient accounts;

  @Test
  void depositarPersisteUsuarioIdEnHistorial() {
    Long id = 1L;
    BigDecimal monto = new BigDecimal("50.00");
    String userId = "demo";
    when(accounts.detalle(id)).thenReturn(new AccountDto(id, "Titular", new BigDecimal("1000.00"), "PREMIUM"));
    when(accounts.depositar(id, monto, userId)).thenReturn(new AccountDto(id, "Titular", new BigDecimal("1050.00"), "PREMIUM"));
    service.depositar(id, monto, userId);
    var list = transactions.findByCuentaOrigenIdOrCuentaDestinoIdOrderByFechaHoraDesc(id, id);
    Assertions.assertFalse(list.isEmpty());
    Assertions.assertEquals(userId, list.get(0).getUsuarioId());
  }
}