package org.sky.service.model;

import java.time.LocalDate;
import org.sky.service.exception.InvalidPromoCodeException;
import org.sky.service.exception.PromoCodeExpiredException;

public class CloudSync {
    private final String title;
    private double basePrice;
    private final String promoCode;
    private final int discountPercent;
    private final LocalDate expirationDate;

    public CloudSync(String title, double basePrice) {
        this(title, basePrice, "SYNC2026", 0, LocalDate.now().plusMonths(6));
    }

    public CloudSync(String title, double basePrice, String promoCode, int discountPercent, LocalDate expirationDate) {
        if (title == null || title.isBlank()) {
            throw new InvalidPromoCodeException("Название опции/промо-пакета не может быть пустым.");
        }
        if (basePrice < 0) {
            throw new InvalidPromoCodeException("Стоимость дополнения не может быть отрицательной.");
        }
        if (promoCode == null || promoCode.isBlank() || !promoCode.matches("^[A-Za-z0-9_-]{3,20}$")) {
            throw new InvalidPromoCodeException("Некорректный код/название опции: " + promoCode);
        }
        if (discountPercent < 0 || discountPercent > 100) {
            throw new InvalidPromoCodeException("Скидка должна быть в диапазоне от 0 до 100%: " + discountPercent);
        }

        this.title = title;
        this.basePrice = basePrice;
        this.promoCode = promoCode;
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    public double getEffectivePrice(int devices) throws PromoCodeExpiredException {
        int safeDevices = Math.max(1, devices);
        double total = basePrice * safeDevices;
        if (discountPercent > 0) {
            if (expirationDate != null && expirationDate.isBefore(LocalDate.now())) {
                throw new PromoCodeExpiredException("Срок действия предложения '" + promoCode + "' истёк (" + expirationDate + ").");
            }
            total = total * (1.0 - discountPercent / 100.0);
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public String getTitle() {
        return title;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice < 0) {
            throw new InvalidPromoCodeException("Стоимость дополнения не может быть отрицательной.");
        }
        this.basePrice = basePrice;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }
}
