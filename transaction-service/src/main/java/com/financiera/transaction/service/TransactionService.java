package com.financiera.transaction.service;

import com.financiera.transaction.domain.TransactionType;
import com.financiera.transaction.dto.AccountDetailDto;
import com.financiera.transaction.dto.AccountDto;
import com.financiera.transaction.exceptions.BusinessException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface TransactionService {
    public AccountDetailDto depositar(Long id, BigDecimal monto, String userId) ;
    public AccountDetailDto retirar(Long id, BigDecimal monto, String userId) ;
    public AccountDetailDto transferir(Long origenId, Long destinoId, BigDecimal monto, String userId) ;
    public AccountDetailDto detalleCuenta(Long id) ;

}
