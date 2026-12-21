package com.elleined.smssenderapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SMSController.class)
class SMSControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SMSService smsService;

    @Test
    void messageReturnsServiceResponseWhenRequestIsValid() throws Exception {
        SMSRequest expected = new SMSRequest("+15551234567", "Hello");
        when(smsService.send(expected)).thenReturn("SMS Sent successfully to +15551234567");

        mockMvc.perform(post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiverNumber": "+15551234567",
                                  "body": "Hello"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("SMS Sent successfully to +15551234567"));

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
}
