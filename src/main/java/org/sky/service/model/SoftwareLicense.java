package org.sky.service.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.sky.service.exception.InvalidSubscriptionException;
import org.sky.service.exception.PromoCodeExpiredException;

public abstract class SoftwareLicense {
    protected static final double BUSINESS_MULTIPLIER = 1.80;
    protected static final double ENTERPRISE_MULTIPLIER = 3.00;

    private final String productName;
    private double basePrice;
    private String tier;
    private final List<CloudSync> appliedOptions = new ArrayList<>();

    public SoftwareLicense(String productName, double basePrice, String tier) {
        if (productName == null || productName.isBlank()) {
            throw new InvalidSubscriptionException("Название подписки/владельца не может быть пустым.");
        }
        if (basePrice <= 0) {
            throw new InvalidSubscriptionException("Базовая стоимость подписки должна быть больше нуля: " + basePrice);
        }

        this.productName = productName;
        this.basePrice = basePrice;
        setTier(tier);
    }

    public SoftwareLicense(String productName, double basePrice) {
        this(productName, basePrice, "Individual");
    }

    public void addOption(CloudSync option) {
        if (option == null) {
            throw new IllegalArgumentException("Передаваемая опция CloudSync не может быть null.");
        }
        appliedOptions.add(option);
    }

    public List<CloudSync> getAppliedOptions() {
        return Collections.unmodifiableList(appliedOptions);
    }

    protected double resolveTierMultiplier() {
        return switch (tier) {
            case "Individual" -> {
                yield 1.0;
            }
            case "Business" -> {
                yield BUSINESS_MULTIPLIER;
            }
            case "Enterprise" -> {
                yield ENTERPRISE_MULTIPLIER;
            }
            default -> {
                System.out.println("[WARN] Неизвестный тариф '" + tier + "'. Применён коэффициент по умолчанию 1.0.");
                yield 1.0;
            }
        };
    }

    public abstract double calculateBillingPrice() throws PromoCodeExpiredException;

    public String getProductName() {
        return productName;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice <= 0) {
            throw new InvalidSubscriptionException("Базовая стоимость подписки должна быть больше нуля: " + basePrice);
        }
        this.basePrice = basePrice;
    }

    public String getTier() {
        return tier;
    }

    public final void setTier(String tier) {
        if (tier == null || tier.isBlank()) {
            this.tier = "Individual";
        } else {
            this.tier = tier;
        }
    }
}
