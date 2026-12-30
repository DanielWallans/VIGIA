package br.com.vigia.api;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
public class SegurancaConfig {

    private static final RequestMatcher ENVIO_DO_AGENTE =
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/eventos");

    @Bean
    SecurityFilterChain seguranca(HttpSecurity http, @Value("${vigia.token}") String token) throws Exception {
        return http
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers("/painel.css", "/vigia.svg", "/fontes/**", "/js/**", "/entrar").permitAll()
                        .requestMatchers(ENVIO_DO_AGENTE).access((usuario, contexto) ->
                                new AuthorizationDecision(agentePodeEnviar(contexto.getRequest(), token)))
                        .anyRequest().authenticated())
                // O agente nao usa cookie, entao esse envio nao precisa da protecao CSRF
                .csrf(csrf -> csrf.ignoringRequestMatchers(ENVIO_DO_AGENTE))
                .exceptionHandling(erros -> erros.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), ENVIO_DO_AGENTE))
                .formLogin(login -> login.loginPage("/entrar").defaultSuccessUrl("/", true).permitAll())
                .logout(saida -> saida.logoutUrl("/sair").logoutSuccessUrl("/entrar?saiu"))
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    /** Com token configurado, ele e obrigatorio. Sem token, so aceita agentes deste computador. */
    private static boolean agentePodeEnviar(HttpServletRequest pedido, String token) {
        if (token.isBlank()) {
            return veioDesteComputador(pedido);
        }
        String recebido = pedido.getHeader("X-Vigia-Token");
        return recebido != null && MessageDigest.isEqual(
                recebido.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean veioDesteComputador(HttpServletRequest pedido) {
        try {
            return InetAddress.getByName(pedido.getRemoteAddr()).isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
