package br.com.fooddesk.estabelecimento;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfException;

@Configuration(proxyBeanMethods = false)
class SegurancaConfig {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(regras -> regras
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/entrar", "/cadastro", "/app.css", "/app.js", "/icone.svg").permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/entrar")
                        .usernameParameter("estabelecimento")
                        .passwordParameter("senha")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/entrar?erro"))
                .logout(sair -> sair
                        .logoutUrl("/sair")
                        .logoutSuccessUrl("/entrar?saiu"))
                // Sessão vencida: o formulário traz um código que já não vale. Pede o login em vez de mostrar erro.
                .exceptionHandling(erros -> erros.accessDeniedHandler((requisicao, resposta, erro) -> {
                    if (erro instanceof CsrfException) {
                        resposta.sendRedirect(requisicao.getContextPath() + "/entrar?expirou");
                    } else {
                        resposta.sendError(403);
                    }
                }))
                .build();
    }

    @Bean
    PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }
}
