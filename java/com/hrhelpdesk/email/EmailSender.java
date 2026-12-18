package com.hrhelpdesk.email;

import java.io.IOException;

/** Anything that can send a plain-text email. Swap providers by writing another implementation. */
public interface EmailSender {
    void send(String to, String subject, String textBody) throws IOException;
}