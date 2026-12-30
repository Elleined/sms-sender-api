package com.elleined.smssenderapi;

import com.twilio.exception.ApiException;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SMSServiceTest {

    @Test
    void sendCreatesMessageViaTwilio() {
        // Arrange
        TwilioRestClient twilioRestClient = mock(TwilioRestClient.class);

        try (MockedStatic<Message> messageMock = mockStatic(Message.class)) {
            MessageCreator creator = TwilioTestSupport.stubQueuedMessage(
                    messageMock, twilioRestClient, "+15557654321", "+15551234567", "Test body");
            SMSService service = new SMSService(twilioRestClient, "+15551234567");

            // Act
            service.send(new SMSRequest("+15557654321", "Test body"));

            // Assert
            verify(creator).create(twilioRestClient);
        }
    }

    @Test
    void sendHandlesTwilioApiExceptionGracefully() {
        // Arrange
        TwilioRestClient twilioRestClient = mock(TwilioRestClient.class);
        MessageCreator creator = mock(MessageCreator.class);
        when(creator.create(twilioRestClient))
                .thenThrow(new ApiException("Twilio unavailable", 503, "503", 503, null));

        try (MockedStatic<Message> messageMock = mockStatic(Message.class)) {
            messageMock.when(() -> Message.creator(
                    any(PhoneNumber.class),
                    any(PhoneNumber.class),
                    anyString()
            )).thenReturn(creator);

            SMSService service = new SMSService(twilioRestClient, "+15551234567");
            SMSRequest request = new SMSRequest("+15557654321", "Test body");

            // Act
            service.send(request);

            // Assert
            verify(creator).create(twilioRestClient);
        }
    }

    @Test
    void sendHandlesUnexpectedRuntimeExceptionGracefully() {
        // Arrange
        TwilioRestClient twilioRestClient = mock(TwilioRestClient.class);
        MessageCreator creator = mock(MessageCreator.class);
        when(creator.create(twilioRestClient))
                .thenThrow(new IllegalStateException("Network timeout"));

        try (MockedStatic<Message> messageMock = mockStatic(Message.class)) {
            messageMock.when(() -> Message.creator(
                    any(PhoneNumber.class),
                    any(PhoneNumber.class),
                    anyString()
            )).thenReturn(creator);

            SMSService service = new SMSService(twilioRestClient, "+15551234567");
            SMSRequest request = new SMSRequest("+15557654321", "Test body");

            // Act
            service.send(request);

            // Assert
            verify(creator).create(twilioRestClient);
        }
    }
}
