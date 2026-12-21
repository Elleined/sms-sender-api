package com.elleined.smssenderapi;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SMSService {
    private static final Logger log = LoggerFactory.getLogger(SMSService.class);

    private final PhoneNumber twilioNumber;

    public SMSService(@Value("${TWILIO_ID}") String sid,
                      @Value("${TWILIO_AUTH_TOKEN}") String authToken,
                      @Value("${TWILIO_NUMBER}") String twilioNumber) {
        this.twilioNumber = new PhoneNumber(twilioNumber);
        Twilio.init(sid, authToken);
    }

    public String send(SMSRequest smsRequest) {
        PhoneNumber receiver = new PhoneNumber(smsRequest.receiverNumber());
        Message message = Message.creator(receiver, twilioNumber, smsRequest.body()).create();
        log.info("Message status {}", message.getStatus());
        return "SMS Sent successfully to " + receiver;
    }
}
