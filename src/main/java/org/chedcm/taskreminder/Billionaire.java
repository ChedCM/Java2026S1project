package org.chedcm.taskreminder;

import java.math.BigDecimal;

public record Billionaire(int rank,
                          String name,
                          BigDecimal netWorthBillions,
                          int age,
                          String country,
                          String source,
                          String industry) {
}
