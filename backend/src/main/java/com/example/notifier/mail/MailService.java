package com.example.notifier.mail;

import com.example.notifier.domain.NotificationTemplate;
import com.example.notifier.domain.PriceSignal;

public interface MailService {
    void send(NotificationTemplate template, PriceSignal signal);
}
