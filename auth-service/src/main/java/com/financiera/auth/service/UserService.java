package com.financiera.auth.service;

import com.financiera.auth.domain.UserAccount;
import com.financiera.auth.repo.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private final UserRepository users;
  // Codificador de contraseñas
  private final PasswordEncoder encoder = new BCryptPasswordEncoder();
// Constructor
  public UserService(UserRepository users)
  { this.users = users; }
// Registrar nuevo usuario
  public void register(String username, String password) {
    if (users.existsByUsername(username)) throw new RuntimeException("Usuario ya existe");
    String hash = encoder.encode(password);
    users.save(new UserAccount(null, username, hash));
  }
// Cargar usuario por nombre de usuario
  public UserAccount loadUsuario(String username) {
    return users.findByUsername(username).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
  }
// Verificar si la contraseña coincide con el hash almacenado
  public boolean matchesUsuario(String raw, String hash) { return encoder.matches(raw, hash); }
  public UserAccount load(String username) { return loadUsuario(username); }
  public boolean matches(String raw, String hash) { return matchesUsuario(raw, hash); }
}