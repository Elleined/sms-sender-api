package com.elleined.smssenderapi;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SMSRequest(
        @NotBlank(message = "Please provide receiver number")
        @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Receiver number must be in E.164 format")
        String receiverNumber,

        @NotBlank(message = "Please provide body")
        @Size(max = 1600, message = "Body must not exceed 1600 characters")
        String body
) {
}
