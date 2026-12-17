package org.sky.service.model;

import org.sky.service.exception.PromoCodeExpiredException;

public class UserSubscription extends SoftwareLicense {

    public UserSubscription(String productName, double basePrice, String tier) {
        super(productName, basePrice, tier);
    }

    public UserSubscription(String productName, double basePrice) {
        super(productName, basePrice);
    }

    @Override
    public double calculateBillingPrice() throws PromoCodeExpiredException {
        double total = getBasePrice() * resolveTierMultiplier();
        for (CloudSync opt : getAppliedOptions()) {
            total += opt.getEffectivePrice(1);
        }
        return Math.round(total * 100.0) / 100.0;
    }
}
