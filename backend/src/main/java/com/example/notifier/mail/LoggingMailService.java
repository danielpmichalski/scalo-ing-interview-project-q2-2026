package com.example.notifier.mail;

import com.example.notifier.domain.NotificationTemplate;
import com.example.notifier.domain.PriceSignal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LoggingMailService implements MailService {

    @Override
    public void send(NotificationTemplate template, PriceSignal signal) {
        String subject = interpolate(template.getSubject(), signal);
        String body = interpolate(template.getBody(), signal);

        template.getRecipients().forEach(recipient ->
            log.info("\nOdbiorca: {}\nTytuł : \"{}\"\nTreść: \"{}\"", recipient.getEmail(), subject, body)
        );
    }

    private String interpolate(String text, PriceSignal signal) {
        if (text == null) return "";
        return text
                .replace("{{itemType}}", signal.itemType())
                .replace("{{price}}", signal.price().toPlainString());
    }
}
