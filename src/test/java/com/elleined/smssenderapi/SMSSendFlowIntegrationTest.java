package com.elleined.smssenderapi;

import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.concurrent.Executor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "twilio.account.sid=AC_TEST_SID",
        "twilio.account.auth_token=TEST_AUTH_TOKEN",
        "twilio.number=+15551234567"
})
@AutoConfigureMockMvc
@Import(SMSSendFlowIntegrationTest.SyncAsyncConfig.class)
class SMSSendFlowIntegrationTest {

    @TestConfiguration
    static class SyncAsyncConfig implements AsyncConfigurer {
        @Override
        public Executor getAsyncExecutor() {
            return new SyncTaskExecutor();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TwilioRestClient twilioRestClient;

    @Test
    void sendFlow_validRequest_invokesTwilioAndReturnsAccepted() throws Exception {
        // Arrange
        MessageCreator creator = mock(MessageCreator.class);
        Message message = mock(Message.class);
        when(creator.create(twilioRestClient)).thenReturn(message);
        when(message.getSid()).thenReturn("SM1234567890abcdef");
        when(message.getStatus()).thenReturn(Message.Status.QUEUED);

        String payload = """
                {
                  "receiverNumber": "+15557654321",
                  "body": "Hello from integration test"
                }
                """;

        try (MockedStatic<Message> messageMock = mockStatic(Message.class)) {
            messageMock.when(() -> Message.creator(
                    eq(new PhoneNumber("+15557654321")),
                    eq(new PhoneNumber("+15551234567")),
                    eq("Hello from integration test")
            )).thenReturn(creator);

            // Act
            ResultActions result = mockMvc.perform(post("/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload));

            // Assert
            result.andExpect(status().isAccepted());
            verify(creator).create(twilioRestClient);
            verify(message).getSid();
            verify(message).getStatus();
        }
    }

    @Test
    void sendFlow_missingReceiverNumber_returnsBadRequestAndSkipsTwilio() throws Exception {
        // Arrange
        String payload = """
                {
                  "body": "Hello without recipient"
                }
                """;

        try (MockedStatic<Message> messageMock = mockStatic(Message.class)) {
            // Act
            ResultActions result = mockMvc.perform(post("/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload));

            // Assert
            result.andExpect(status().isBadRequest());
            messageMock.verify(() -> Message.creator(
                    any(PhoneNumber.class),
                    any(PhoneNumber.class),
                    anyString()
            ), never());
        }
    }
}
