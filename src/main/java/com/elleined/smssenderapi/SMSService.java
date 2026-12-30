package com.elleined.smssenderapi;

import com.twilio.exception.ApiException;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SMSService {
    private static final Logger log = LoggerFactory.getLogger(SMSService.class);

    private final TwilioRestClient twilioRestClient;
    private final PhoneNumber twilioNumber;

    public SMSService(TwilioRestClient twilioRestClient,
                      @Value("${twilio.number}") String twilioNumber) {
        this.twilioRestClient = twilioRestClient;
        this.twilioNumber = new PhoneNumber(twilioNumber);
    }

    @Async
    public void send(SMSRequest smsRequest) {
        PhoneNumber receiver = new PhoneNumber(smsRequest.receiverNumber());
        try {
            Message message = Message.creator(receiver, twilioNumber, smsRequest.body()).create(twilioRestClient);
            log.info("SMS {} queued with status {}", message.getSid(), message.getStatus());
        } catch (ApiException ex) {
            log.error("Failed to send SMS via Twilio (code={}, status={}): {}",
                    ex.getCode(), ex.getStatusCode(), ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            log.error("Unexpected error while sending SMS via Twilio", ex);
        }
    }
}
