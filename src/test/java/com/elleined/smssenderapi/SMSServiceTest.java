package com.elleined.smssenderapi;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class SMSServiceTest {

    @Test
    void sendCreatesMessageViaTwilioAndReturnsConfirmation() {
        MessageCreator creator = mock(MessageCreator.class);
        Message message = mock(Message.class);
        when(creator.create()).thenReturn(message);
        when(message.getStatus()).thenReturn(Message.Status.QUEUED);

        try (MockedStatic<Twilio> twilioMock = mockStatic(Twilio.class);
             MockedStatic<Message> messageMock = mockStatic(Message.class)) {
            messageMock.when(() -> Message.creator(
                    eq(new PhoneNumber("+15557654321")),
                    eq(new PhoneNumber("+15551234567")),
                    eq("Test body")
            )).thenReturn(creator);

            SMSService service = new SMSService("AC_TEST_SID", "TEST_AUTH_TOKEN", "+15551234567");
            String result = service.send(new SMSRequest("+15557654321", "Test body"));

            twilioMock.verify(() -> Twilio.init("AC_TEST_SID", "TEST_AUTH_TOKEN"));
            assertThat(result).isEqualTo("SMS Sent successfully to +15557654321");
        }
    }
}
