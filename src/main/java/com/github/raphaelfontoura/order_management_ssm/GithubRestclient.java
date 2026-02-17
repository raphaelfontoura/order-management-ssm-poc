package com.github.raphaelfontoura.order_management_ssm;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
// import io.micrometer.tracing.SpanName;
import io.opentelemetry.api.GlobalOpenTelemetry;

@Service
public class GithubRestclient {

    RestClient restClient = RestClient.builder().baseUrl("https://api.github.com").build();

    private final Tracer tracer = GlobalOpenTelemetry.getTracer(
            GithubRestclient.class.getName(),
            "1.0.0");

    // @SpanName("github.getUserInfo")
    public String getUserInfo(String username) {
        Span span = tracer.spanBuilder("github.getUserInfo")
                .setAttribute("github.username", username)
                .startSpan();
        try(var scope = span.makeCurrent()) {
            span.addEvent("Iniciando chamada ao Github.");

            long startTime = System.currentTimeMillis();
            String response = restClient.get()
                    .uri("/users/" + username)
                    .retrieve()
                    .body(String.class);
            long duration = System.currentTimeMillis() - startTime;
            span.setAttribute("github.request.duration", duration);

            span.addEvent("Chamada ao Github finalizada.");
            return response;
        } catch (Exception e) {
            span.recordException(e);
            span.addEvent("Erro na chamada ao Github: " + e.getMessage());
            throw e;
        } finally {
            span.end();
        }
    }

}
