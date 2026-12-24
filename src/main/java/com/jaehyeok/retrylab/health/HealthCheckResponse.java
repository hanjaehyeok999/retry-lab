package com.jaehyeok.retrylab.health;

import java.time.LocalDateTime;

/*@Getter
@AllArgsConstructor*/
public record HealthCheckResponse(
        String status,
        String service,
        LocalDateTime timestamp
) {

    /*private String status;
    *//*private String service;
    private LocalDateTime timeStamp;*//*

    @JsonProperty("service_name")
    private String service;

    @JsonIgnore
    private LocalDateTime timestamp;
*/
}
