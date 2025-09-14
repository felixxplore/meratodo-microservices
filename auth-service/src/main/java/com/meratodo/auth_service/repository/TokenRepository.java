package com.meratodo.auth_service.repository;

import com.meratodo.auth_service.enums.TokenType;
import com.meratodo.auth_service.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {

  Optional<Token>  findByTokenAndType(String toke, TokenType type);
  List<Token> findByEmailAndType(String email, TokenType type);

}
