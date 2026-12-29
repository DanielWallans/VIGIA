package br.com.vigia.api;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class TesteController {

    private final RestClient cliente = RestClient.builder()
            .requestFactory(new SimpleClientHttpRequestFactory())
            .build();

    @GetMapping("/teste-conexao")
    public String testar() {
        cliente.get()
                .uri("https://example.com")
                .retrieve()
                .toBodilessEntity();
        return "Conexao feita";
    }
}