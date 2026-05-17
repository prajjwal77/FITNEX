package com.FITNEX.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

        private final OAuth2LoginSuccessHandler oauth2LoginSuccessHandler;

        public SecurityConfig(
                        OAuth2LoginSuccessHandler oauth2LoginSuccessHandler) {

                this.oauth2LoginSuccessHandler = oauth2LoginSuccessHandler;
        }

        @Bean
        public PasswordEncoder passwordEncoder() {

                return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationManager authenticationManager(
                        AuthenticationConfiguration config)
                        throws Exception {

                return config.getAuthenticationManager();
        }

        @Bean
        public SecurityFilterChain filterChain(
                        HttpSecurity http) throws Exception {

                http

                                .csrf(csrf -> csrf.disable())

                                .authorizeHttpRequests(auth -> auth

                                                .requestMatchers(
                                                                "/",
                                                                "/auth/**",
                                                                "/css/**",
                                                                "/js/**",
                                                                "/images/**",
                                                                "/shop/**",
                                                                "/product/**",
                                                                "/search",
                                                                "/oauth2/**")
                                                .permitAll()

                                                .requestMatchers("/admin/**")
                                                .hasRole("ADMIN")

                                                .requestMatchers(
                                                                "/cart/**",
                                                                "/orders/**",
                                                                "/profile/**")
                                                .authenticated()

                                                .anyRequest().permitAll())

                                /*
                                 * ======================
                                 * FORM LOGIN
                                 * ======================
                                 */

                                .formLogin(form -> form

                                                .loginPage("/auth/login")

                                                .loginProcessingUrl(
                                                                "/auth/process-login")

                                                .usernameParameter("email")

                                                .passwordParameter("password")

                                                .defaultSuccessUrl("/", true)

                                                .failureUrl(
                                                                "/auth/login?error=true")

                                                .permitAll()

                                )

                                /*
                                 * ======================
                                 * GOOGLE LOGIN
                                 * ======================
                                 */

                                .oauth2Login(oauth -> oauth

                                                .loginPage("/auth/login")

                                                .successHandler(
                                                                oauth2LoginSuccessHandler)

                                )

                                /*
                                 * ======================
                                 * LOGOUT
                                 * ======================
                                 */

                                .logout(logout -> logout

                                                .logoutUrl("/auth/logout")

                                                .logoutSuccessUrl("/")

                                                .permitAll()

                                );

                return http.build();
        }
}