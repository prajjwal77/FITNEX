package com.FITNEX.config;

import java.io.IOException;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.FITNEX.model.User;
import com.FITNEX.repository.UserRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2LoginSuccessHandler
          implements AuthenticationSuccessHandler {

     private final UserRepository userRepository;

     public OAuth2LoginSuccessHandler(
               UserRepository userRepository) {

          this.userRepository = userRepository;
     }

     @Override
     public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
               Authentication authentication)

               throws IOException, ServletException {

          OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

          String email = oauthUser.getAttribute("email");

          String name = oauthUser.getAttribute("name");

          Optional<User> existingUser = userRepository.findByEmail(email);

          if (existingUser.isEmpty()) {

               User user = new User();

               String[] split = name.split(" ", 2);

               user.setFirstName(split[0]);

               user.setLastName(
                         split.length > 1
                                   ? split[1]
                                   : "");

               user.setEmail(email);

               user.setPassword("GOOGLE_USER");

               user.setRole("ROLE_USER");

               user.setEnabled(true);

               userRepository.save(user);
          }

          response.sendRedirect("/");
     }
}