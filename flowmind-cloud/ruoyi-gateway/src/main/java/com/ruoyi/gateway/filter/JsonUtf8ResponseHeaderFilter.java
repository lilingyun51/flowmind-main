package com.ruoyi.gateway.filter;

import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

/**
 * Ensure JSON responses declare UTF-8 so browser clients decode Chinese text correctly.
 */
@Component
public class JsonUtf8ResponseHeaderFilter implements WebFilter
{
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain)
    {
        exchange.getResponse().beforeCommit(() -> {
            MediaType contentType = exchange.getResponse().getHeaders().getContentType();
            if (contentType != null
                    && MediaType.APPLICATION_JSON.isCompatibleWith(contentType)
                    && contentType.getCharset() == null)
            {
                exchange.getResponse().getHeaders()
                        .setContentType(new MediaType(contentType, StandardCharsets.UTF_8));
            }
            return Mono.empty();
        });
        return chain.filter(exchange);
    }
}
