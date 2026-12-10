package com.courier.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Price = base fee + (rate per kg x weight) + fragile surcharge, in INR. */
public final class CostCalculator {
    private CostCalculator() { }

    public static BigDecimal calculate(String service, String packageType, BigDecimal weightKg) {
        int base; int perKg;
        switch (service) {
            case "EXPRESS":   base = 90;  perKg = 35; break;
            case "OVERNIGHT": base = 160; perKg = 60; break;
            default:          base = 40;  perKg = 20; break;
        }
        BigDecimal total = BigDecimal.valueOf(base)
                .add(BigDecimal.valueOf(perKg).multiply(weightKg));
        if ("FRAGILE".equals(packageType)) total = total.add(BigDecimal.valueOf(30));
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
