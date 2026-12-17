package org.sky.service.billing;

import java.util.HashMap;
import java.util.Map;
import org.sky.service.exception.DuplicateSubscriptionException;
import org.sky.service.exception.InsufficientFundsException;
import org.sky.service.exception.InvalidEmailException;
import org.sky.service.exception.PromoCodeExpiredException;
import org.sky.service.exception.SubscriptionNotFoundException;
import org.sky.service.model.SoftwareLicense;
import org.sky.service.service.NotificationService;

public class LicenseServer {
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private static int totalSubscribersCount = 0;
    private static double totalRevenue = 0.0;

    private final NotificationService notificationService;
    private final Map<String, SoftwareLicense> database = new HashMap<>();
    private final Map<String, Double> balances = new HashMap<>();

    public LicenseServer(NotificationService notificationService) {
        if (notificationService == null) {
            throw new IllegalArgumentException("NotificationService не может быть null.");
        }
        this.notificationService = notificationService;
    }

    public void registerSubscription(String email, SoftwareLicense sub, double initialBalance)
            throws DuplicateSubscriptionException {
        if (email == null || !email.matches(EMAIL_REGEX)) {
            throw new InvalidEmailException("Некорректный email при регистрации: " + email);
        }
        if (sub == null) {
            throw new IllegalArgumentException("Подписка не может быть null.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным: " + initialBalance);
        }
        if (database.containsKey(email)) {
            throw new DuplicateSubscriptionException("Подписка с email '" + email + "' уже зарегистрирована.");
        }

        database.put(email, sub);
        balances.put(email, initialBalance);
    }

    public void processPaymentByEmail(String email)
            throws SubscriptionNotFoundException, InsufficientFundsException, PromoCodeExpiredException {
        SoftwareLicense sub = database.get(email);
        if (sub == null) {
            throw new SubscriptionNotFoundException("Пользователь с email " + email + " не зарегистрирован в системе!");
        }

        try {
            double finalPrice = sub.calculateBillingPrice();
            double currentBalance = balances.getOrDefault(email, 0.0);

            if (currentBalance < finalPrice) {
                throw new InsufficientFundsException(
                        String.format("Недостаточно средств для %s: баланс %.2f, требуется %.2f",
                                email, currentBalance, finalPrice)
                );
            }

            balances.put(email, Math.round((currentBalance - finalPrice) * 100.0) / 100.0);
            totalSubscribersCount++;
            totalRevenue = Math.round((totalRevenue + finalPrice) * 100.0) / 100.0;

            String message = String.format(
                    "Оплачена подписка '%s' (тариф: %s). Списано: %.2f",
                    sub.getProductName(),
                    sub.getTier(),
                    finalPrice
            );
            notificationService.sendNotification(message, email);
        } finally {
            System.out.println("[LOG] Завершена попытка проведения платежа для: " + email);
        }
    }

    public static int getTotalSubscribersCount() {
        return totalSubscribersCount;
    }

    public static double getTotalRevenue() {
        return totalRevenue;
    }

    public static void printGlobalStats() {
        System.out.println("\nГлобальная статистика LicenseServer");
        System.out.println("Всего оплаченных подписок: " + totalSubscribersCount);
        System.out.printf("Общая выручка: %.2f%n", totalRevenue);
    }
}
