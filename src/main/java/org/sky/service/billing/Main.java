package org.sky.service.billing;

import org.sky.service.exception.DuplicateSubscriptionException;
import org.sky.service.exception.InsufficientFundsException;
import org.sky.service.exception.InvalidEmailException;
import org.sky.service.exception.InvalidPromoCodeException;
import org.sky.service.exception.InvalidSubscriptionException;
import org.sky.service.exception.PromoCodeExpiredException;
import org.sky.service.exception.SubscriptionNotFoundException;
import java.time.LocalDate;
import org.sky.service.model.CloudSync;
import org.sky.service.model.CorporateSubscription;
import org.sky.service.model.UserSubscription;
import org.sky.service.service.impl.EmailNotification;

public class Main {
    public static void main(String[] args) {
        LicenseServer server = new LicenseServer(new EmailNotification());

        CloudSync gitSync = new CloudSync("Git Cloud Sync", 150.0, "GIT2026", 10, LocalDate.now().plusMonths(3));
        CloudSync backupSync = new CloudSync("Auto Backup", 250.0);
        CloudSync teamSync = new CloudSync("Team Workspace", 300.0);

        UserSubscription userSub = new UserSubscription("CodePulse IDE", 500.0, "Business");
        userSub.addOption(gitSync);
        userSub.addOption(backupSync);

        CorporateSubscription corpSub = new CorporateSubscription("DesignSuite Team", 1000.0, "Enterprise", 3);
        corpSub.addOption(teamSync);
        corpSub.addOption(backupSync);

        try {
            server.registerSubscription("user@example.com", userSub, 5000.0);
            server.registerSubscription("corp@company.ru", corpSub, 50000.0);
        } catch (DuplicateSubscriptionException e) {
            System.out.println("[ОШИБКА РЕГИСТРАЦИИ] " + e.getMessage());
        }

        // Сценарий 1: Успешная оплата существующего пользователя
        System.out.println("\nСценарий 1: Успешная оплата");
        try {
            server.processPaymentByEmail("user@example.com");
            server.processPaymentByEmail("corp@company.ru");
        } catch (SubscriptionNotFoundException | InsufficientFundsException | PromoCodeExpiredException e) {
            System.out.println("[ОШИБКА ОПЛАТЫ] " + e.getMessage());
        }

        // Сценарий 2: Проверяемое исключение SubscriptionNotFoundException
        System.out.println("\nСценарий 2: Несуществующий email");
        try {
            server.processPaymentByEmail("fake@mail.com");
        } catch (SubscriptionNotFoundException e) {
            System.out.println("[CHECKED ИСКЛЮЧЕНИЕ] " + e.getMessage());
        } catch (InsufficientFundsException | PromoCodeExpiredException e) {
            System.out.println("[ОШИБКА ОПЛАТЫ] " + e.getMessage());
        }

        // Сценарий 3: Непроверяемое исключение InvalidSubscriptionException
        System.out.println("\nСценарий 3: Некорректная подписка");
        try {
            new UserSubscription("BrokenApp", -100.0, "Individual");
        } catch (InvalidSubscriptionException e) {
            System.out.println("[UNCHECKED ИСКЛЮЧЕНИЕ] " + e.getMessage());
        }

        System.out.println("\nДополнительные проверки исключений");
        try {
            server.registerSubscription("user@example.com", userSub, 1000.0);
        } catch (DuplicateSubscriptionException e) {
            System.out.println("[ДУБЛИКАТ] " + e.getMessage());
        }

        try {
            CloudSync expiredOption = new CloudSync("Old Pack", 100.0, "OLD2020", 20, LocalDate.now().minusDays(1));
            UserSubscription expiredSub = new UserSubscription("Editor", 400.0);
            expiredSub.addOption(expiredOption);
            server.registerSubscription("expired@example.com", expiredSub, 5000.0);
            server.processPaymentByEmail("expired@example.com");
        } catch (PromoCodeExpiredException e) {
            System.out.println("[ПРОМОКОД ИСТЁК] " + e.getMessage());
        } catch (DuplicateSubscriptionException | SubscriptionNotFoundException | InsufficientFundsException e) {
            System.out.println("[ОШИБКА ОБРАБОТКИ] " + e.getMessage());
        }

        try {
            UserSubscription poorUser = new UserSubscription("ProTool", 2000.0, "Enterprise");
            server.registerSubscription("poor@example.com", poorUser, 100.0);
            server.processPaymentByEmail("poor@example.com");
        } catch (InsufficientFundsException e) {
            System.out.println("[НЕХВАТКА СРЕДСТВ] " + e.getMessage());
        } catch (DuplicateSubscriptionException | SubscriptionNotFoundException | PromoCodeExpiredException e) {
            System.out.println("[ОШИБКА ОБРАБОТКИ] " + e.getMessage());
        }

        try {
            new CloudSync("Bad Promo", 50.0, "bad promo", 150, LocalDate.now().plusDays(5));
        } catch (InvalidPromoCodeException e) {
            System.out.println("[НЕКОРРЕКТНЫЙ ПРОМОКОД] " + e.getMessage());
        }

        try {
            server.registerSubscription("wrong-email", userSub, 1000.0);
        } catch (InvalidEmailException e) {
            System.out.println("[НЕКОРРЕКТНЫЙ EMAIL] " + e.getMessage());
        } catch (DuplicateSubscriptionException e) {
            System.out.println("[ДУБЛИКАТ] " + e.getMessage());
        }

        try {
            userSub.addOption(null);
        } catch (IllegalArgumentException e) {
            System.out.println("[НЕКОРРЕКТНАЯ ОПЦИЯ] " + e.getMessage());
        }

        LicenseServer.printGlobalStats();
    }
}
