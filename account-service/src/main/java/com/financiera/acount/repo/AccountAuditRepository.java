package com.financiera.acount.repo;

import com.financiera.acount.domain.AccountAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountAuditRepository extends JpaRepository<AccountAudit, Long> {
}