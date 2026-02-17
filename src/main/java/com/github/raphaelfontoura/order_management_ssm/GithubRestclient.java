package com.github.raphaelfontoura.order_management_ssm;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import io.micrometer.core.annotation.Timed;
import io.micrometer.tracing.SpanName;
import io.micrometer.tracing.annotation.SpanTag;
import io.micrometer.tracing.annotation.NewSpan;

@Service
public class GithubRestclient {

    RestClient restClient = RestClient.builder().baseUrl("https://api.github.com").build();

    @NewSpan
    @SpanName("githubRestClient")
    @Timed(value = "github.api.call", description = "Time taken to call GitHub API")
    public String getUserInfo(@SpanTag("username") String username) {
            return restClient.get()
                    .uri("/users/" + username)
                    .retrieve()
                    .body(String.class);
    }

}
