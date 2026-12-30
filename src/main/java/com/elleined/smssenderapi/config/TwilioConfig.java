package com.elleined.smssenderapi.config;

import com.twilio.http.TwilioRestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TwilioConfig {

    @Bean
    public TwilioRestClient twilioRestClient(@Value("${twilio.account.sid}") String sid,
                                             @Value("${twilio.account.auth_token}") String authToken) {
        return new TwilioRestClient.Builder(sid, authToken).build();
    }
}
