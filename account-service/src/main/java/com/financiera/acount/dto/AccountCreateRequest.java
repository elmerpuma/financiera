package com.financiera.acount.dto;

import com.financiera.acount.domain.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountCreateRequest {
    @NotBlank
    private String titular;
    @NotNull
    @PositiveOrZero
    private BigDecimal saldo;
    @NotNull
    private AccountType tipoCuenta;
}