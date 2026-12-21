package com.elleined.smssenderapi;

import com.twilio.Twilio;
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

    private final PhoneNumber twilioNumber;

    public SMSService(@Value("${twilio.account.sid}") String sid,
                      @Value("${twilio.account.auth_token}") String authToken,
                      @Value("${twilio.number}") String twilioNumber) {
        this.twilioNumber = new PhoneNumber(twilioNumber);
        Twilio.init(sid, authToken);
    }

    @Async
    public void send(SMSRequest smsRequest) {
        PhoneNumber receiver = new PhoneNumber(smsRequest.receiverNumber());
        Message message = Message.creator(receiver, twilioNumber, smsRequest.body()).create();
        log.info("{} SMS sent successfully to {}", message.getStatus(), receiver);
    }
}
