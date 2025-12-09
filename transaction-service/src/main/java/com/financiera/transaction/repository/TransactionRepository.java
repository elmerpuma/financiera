package com.financiera.transaction.repository;

import com.financiera.transaction.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
  List<Transaction> findByCuentaOrigenIdOrCuentaDestinoIdOrderByFechaHoraDesc(Long origenId, Long destinoId);
}