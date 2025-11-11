package com.lmp.demoGoogleLogin.repository;

import com.lmp.demoGoogleLogin.entity.OauthToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OauthTokenRepository extends JpaRepository<OauthToken, Long> {
    // Agregar este método para buscar por accessToken
    OauthToken findByAccessToken(String accessToken);

}

