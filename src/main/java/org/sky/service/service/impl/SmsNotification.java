package org.sky.service.service.impl;

import org.sky.service.service.NotificationService;

public class SmsNotification implements NotificationService {
    private static final String PHONE_REGEX = "^(\\+7|8)\\d{10}$";

    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient == null || !recipient.matches(PHONE_REGEX)) {
            throw new IllegalArgumentException("Некорректный номер телефона получателя: " + recipient);
        }
        System.out.println("[SMS] На номер " + recipient + " отправлено сообщение: " + message);
    }
}
