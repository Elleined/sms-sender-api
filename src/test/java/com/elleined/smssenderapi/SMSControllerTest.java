package com.elleined.smssenderapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SMSController.class)
class SMSControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SMSService smsService;

    @Test
    void messageReturnsAcceptedAndDelegatesToServiceWhenRequestIsValid() throws Exception {
        SMSRequest expected = new SMSRequest("+15551234567", "Hello");

        mockMvc.perform(post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiverNumber": "+15551234567",
                                  "body": "Hello"
                                }
                                """))
                .andExpect(status().isAccepted());

        verify(smsService).send(expected);
    }

    @Test
    void messageReturnsBadRequestWhenReceiverNumberIsMissing() throws Exception {
        mockMvc.perform(post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "body": "Hello"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(smsService);
    }

    @Test
    void messageReturnsBadRequestWhenBodyIsMissing() throws Exception {
        mockMvc.perform(post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiverNumber": "+15551234567"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(smsService);
    }

    @Test
    void messageReturnsBadRequestWhenPayloadIsEmptyObject() throws Exception {
        // Arrange
        String emptyJsonPayload = "{}";

        // Act & Assert
        mockMvc.perform(post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyJsonPayload))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(smsService);
    }

    @Test
    void messageReturnsBadRequestWhenRequestBodyIsMalformedJson() throws Exception {
        // Arrange
        String malformedPayload = """
                { "receiverNumber": "+15551234567", "body":
                """;

        // Act & Assert
        mockMvc.perform(post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedPayload))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(smsService);
    }

    @Test
    void messageReturnsBadRequestWhenReceiverNumberIsNotE164() throws Exception {
        // Arrange
        String invalidNumberPayload = """
                {
                  "receiverNumber": "09171234567",
                  "body": "Hello"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidNumberPayload))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(smsService);
    }

    @Test
    void messageReturnsBadRequestWhenBodyIsBlank() throws Exception {
        // Arrange
        String blankBodyPayload = """
                {
                  "receiverNumber": "+15551234567",
                  "body": "   "
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blankBodyPayload))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(smsService);
    }

    @Test
    void messageReturnsBadRequestWhenBodyExceedsMaxLength() throws Exception {
        // Arrange
        String oversizedBody = "a".repeat(1601);
        String payload = """
                {
                  "receiverNumber": "+15551234567",
                  "body": "%s"
                }
                """.formatted(oversizedBody);

        // Act
        var result = mockMvc.perform(post("/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));

        // Assert
        result.andExpect(status().isBadRequest());
        verifyNoInteractions(smsService);
    }

    @Test
    void messageReturnsBadRequestWhenReceiverNumberIsBlank() throws Exception {
        // Arrange
        String payload = """
                {
                  "receiverNumber": "   ",
                  "body": "Hello"
                }
                """;

        // Act
        var result = mockMvc.perform(post("/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));

        // Assert
        result.andExpect(status().isBadRequest());
        verifyNoInteractions(smsService);
    }
}
