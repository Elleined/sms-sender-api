package com.elleined.smssenderapi;

import jakarta.validation.constraints.NotNull;

public record SMSRequest(
        @NotNull(message = "Please provide receiver number")
        String receiverNumber,

        @NotNull(message = "Please provide body")
        String body
) {
}
