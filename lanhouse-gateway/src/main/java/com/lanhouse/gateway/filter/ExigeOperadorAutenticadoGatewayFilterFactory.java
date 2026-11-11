package com.lanhouse.gateway.filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Só deixa a requisição seguir se o cookie de sessão pertencer a um operador logado.
 * A sessão continua sendo do Serviço Núcleo, então a checagem é feita perguntando
 * a ele (GET /api/auth/me, que exige perfil ADM) com o mesmo cookie do navegador.
 *
 * Uso na rota: filters: - ExigeOperadorAutenticado
 */
@Component
public class ExigeOperadorAutenticadoGatewayFilterFactory extends AbstractGatewayFilterFactory<Object> {

    private static final String CORPO_NAO_AUTENTICADO = "{\"mensagem\":\"Não autenticado\"}";

    private final WebClient nucleoClient;

    public ExigeOperadorAutenticadoGatewayFilterFactory(WebClient.Builder webClientBuilder,
                                                        @Value("${lanhouse.servicos.nucleo-url}") String nucleoUrl) {
        super(Object.class);
        this.nucleoClient = webClientBuilder.baseUrl(nucleoUrl).build();
    }

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            String cookie = exchange.getRequest().getHeaders().getFirst(HttpHeaders.COOKIE);
            if (cookie == null || cookie.isBlank()) {
                return negar(exchange);
            }

            return nucleoClient.get()
                    .uri("/api/auth/me")
                    .header(HttpHeaders.COOKIE, cookie)
                    .exchangeToMono(resposta -> resposta.releaseBody()
                            .thenReturn(resposta.statusCode().is2xxSuccessful()))
                    .onErrorReturn(false)
                    .flatMap(autenticado -> autenticado ? chain.filter(exchange) : negar(exchange));
        };
    }

    private Mono<Void> negar(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer corpo = response.bufferFactory().wrap(CORPO_NAO_AUTENTICADO.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(corpo));
    }
}
