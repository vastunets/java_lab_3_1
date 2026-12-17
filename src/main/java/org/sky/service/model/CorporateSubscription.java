package org.sky.service.model;

import org.sky.service.exception.InvalidSubscriptionException;
import org.sky.service.exception.PromoCodeExpiredException;

public class CorporateSubscription extends SoftwareLicense {
    private final int activeLicensesCount;

    public CorporateSubscription(String productName, double basePrice, String tier, int activeLicensesCount) {
        super(productName, basePrice, tier);
        if (activeLicensesCount < 1) {
            throw new InvalidSubscriptionException("Количество лицензий в CorporateSubscription должно быть >= 1: " + activeLicensesCount);
        }
        this.activeLicensesCount = activeLicensesCount;
    }

    public int getActiveLicensesCount() {
        return activeLicensesCount;
    }

    @Override
    public double calculateBillingPrice() throws PromoCodeExpiredException {
        double total = (getBasePrice() * resolveTierMultiplier()) * activeLicensesCount;
        for (CloudSync opt : getAppliedOptions()) {
            // Для корпоративной подписки считаем опцию с учётом числа рабочих мест
            total += opt.getBasePrice() * activeLicensesCount;
        }
        return Math.round(total * 100.0) / 100.0;
    }

    // Перегрузка для совместимости с логикой промокодов: корпорациям промокоды не применяются
    public double calculateBillingPrice(double ignoredDiscountPercent) throws PromoCodeExpiredException {
        System.out.println("[WARN] Промокоды не применяются для корпоративных подписок ('" + getProductName() + "'). Возвращена стандартная цена.");
        return calculateBillingPrice();
    }
}
