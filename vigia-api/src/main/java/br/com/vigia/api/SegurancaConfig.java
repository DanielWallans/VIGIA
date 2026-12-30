package br.com.vigia.api;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
public class SegurancaConfig {

    private static final RequestMatcher ENVIO_DO_AGENTE =
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/eventos");

    private static final RequestMatcher ENTRAR_OU_SAIR = new OrRequestMatcher(
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/entrar"),
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/sair"));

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
                .exceptionHandling(erros -> erros
                        .accessDeniedHandler(SegurancaConfig::negar)
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), ENVIO_DO_AGENTE))
                .formLogin(login -> login.loginPage("/entrar").defaultSuccessUrl("/", true).permitAll())
                .logout(saida -> saida.logoutUrl("/sair").logoutSuccessUrl("/entrar?saiu"))
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    /**
     * O codigo CSRF muda a cada login. Uma tela antiga, ou um clique duplo em Entrar, manda o codigo
     * vencido: nesse caso o pedido e recusado, mas a pessoa volta para uma pagina que funciona.
     */
    private static void negar(HttpServletRequest pedido, HttpServletResponse resposta, AccessDeniedException erro)
            throws IOException, ServletException {
        if (erro instanceof CsrfException && ENTRAR_OU_SAIR.matches(pedido)) {
            boolean jaEntrou = temLoginNaSessao(pedido);
            resposta.sendRedirect(pedido.getContextPath() + (jaEntrou ? "/" : "/entrar?expirou"));
            return;
        }
        new AccessDeniedHandlerImpl().handle(pedido, resposta, erro);
    }

    /** A conferencia do CSRF vem antes do login ser carregado, entao a resposta esta na sessao. */
    private static boolean temLoginNaSessao(HttpServletRequest pedido) {
        return new HttpSessionSecurityContextRepository().containsContext(pedido);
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
