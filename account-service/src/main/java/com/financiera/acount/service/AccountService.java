package com.financiera.acount.service;

import com.financiera.acount.dto.AccountDto;
import com.financiera.acount.dto.AccountCreateRequest;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    List<AccountDto> listar();
    AccountDto BuscarCuentaporId(Long id);
    AccountDto depositar(Long id, BigDecimal monto, String userId);
    AccountDto retirar(Long id, BigDecimal monto, String userId);
    AccountDto CrearCuenta(AccountCreateRequest cuenta, String userId);
}