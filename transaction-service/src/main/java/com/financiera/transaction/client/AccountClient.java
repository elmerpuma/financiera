package com.financiera.transaction.client;

import com.financiera.transaction.dto.AccountDto;
import com.financiera.transaction.exceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.util.List;

@Component
public class AccountClient {
  private final RestTemplate restTemplate = new RestTemplate();
  private final String baseUrl;

  public AccountClient(@Value("${account-service.base-url}") String baseUrl) {
    this.baseUrl = baseUrl;
  }

  public List<AccountDto> listar() {
    ResponseEntity<AccountDto[]> resp = restTemplate.getForEntity(baseUrl + "/cuentas", AccountDto[].class);
    return List.of(resp.getBody());
  }

  public AccountDto detalle(Long id) {
    try {
      return restTemplate.getForObject(baseUrl + "/cuentas/" + id, AccountDto.class);
    } catch (HttpClientErrorException.NotFound ex) {
      throw new NotFoundException("Cuenta no encontrada");
    }
  }

  public AccountDto depositar(Long id, BigDecimal monto) {
    var body = java.util.Map.of("monto", monto);
    return restTemplate.postForObject(baseUrl + "/cuentas/" + id + "/depositar", body, AccountDto.class);
  }

  public AccountDto retirar(Long id, BigDecimal monto) {
    var body = java.util.Map.of("monto", monto);
    return restTemplate.postForObject(baseUrl + "/cuentas/" + id + "/retirar", body, AccountDto.class);
  }

  public AccountDto depositar(Long id, BigDecimal monto, String userId) {
    var body = java.util.Map.of("monto", monto);
    org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
    if (userId != null) headers.add("X-User-Id", userId);
    org.springframework.http.HttpEntity<java.util.Map<String, java.math.BigDecimal>> entity = new org.springframework.http.HttpEntity<>(body, headers);
    return restTemplate.postForObject(baseUrl + "/cuentas/" + id + "/depositar", entity, AccountDto.class);
  }

  public AccountDto retirar(Long id, BigDecimal monto, String userId) {
    var body = java.util.Map.of("monto", monto);
    org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
    if (userId != null) headers.add("X-User-Id", userId);
    org.springframework.http.HttpEntity<java.util.Map<String, java.math.BigDecimal>> entity = new org.springframework.http.HttpEntity<>(body, headers);
    return restTemplate.postForObject(baseUrl + "/cuentas/" + id + "/retirar", entity, AccountDto.class);
  }
}