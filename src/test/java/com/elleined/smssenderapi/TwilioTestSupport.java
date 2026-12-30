package com.elleined.smssenderapi;

import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;
import org.mockito.MockedStatic;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

final class TwilioTestSupport {

    private TwilioTestSupport() {
    }

    static MessageCreator stubQueuedMessage(MockedStatic<Message> messageMock,
                                            TwilioRestClient twilioRestClient,
                                            String receiver,
                                            String sender,
                                            String body) {
        MessageCreator creator = mock(MessageCreator.class);
        Message message = mock(Message.class);
        when(creator.create(twilioRestClient)).thenReturn(message);
        when(message.getSid()).thenReturn("SM1234567890abcdef");
        when(message.getStatus()).thenReturn(Message.Status.QUEUED);

        messageMock.when(() -> Message.creator(
                eq(new PhoneNumber(receiver)),
                eq(new PhoneNumber(sender)),
                eq(body)
        )).thenReturn(creator);
        return creator;
    }
}
