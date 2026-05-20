package org.example;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class LeaseContract extends Contract {

    public LeaseContract(
            String date,
            String customerName,
            String customerEmail,
            Vehicle vehicleSold
    ) {

        super(
                date,
                customerName,
                customerEmail,
                vehicleSold
        );
    }

    public BigDecimal getExpectedEndingValue() {

        return getVehicleSold()
                .getPrice()
                .multiply(
                        new BigDecimal("0.50")
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    public BigDecimal getLeaseFee() {

        return getVehicleSold()
                .getPrice()
                .multiply(
                        new BigDecimal("0.07")
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    @Override
    public BigDecimal getTotalPrice() {

        return getVehicleSold()
                .getPrice()
                .add(
                        getLeaseFee()
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    @Override
    public BigDecimal getMonthlyPayment() {

        BigDecimal financedAmount =
                getTotalPrice()
                        .subtract(
                                getExpectedEndingValue()
                        );

        BigDecimal annualRate =
                new BigDecimal(
                        "0.04"
                );

        int months = 36;

        BigDecimal monthlyRate =
                annualRate.divide(
                        new BigDecimal("12"),
                        10,
                        RoundingMode.HALF_UP
                );

        BigDecimal numerator =
                financedAmount.multiply(
                        monthlyRate
                );

        double power =
                Math.pow(
                        1 +
                                monthlyRate.doubleValue(),
                        -months
                );

        BigDecimal denominator =
                BigDecimal.ONE.subtract(
                        new BigDecimal(
                                power,
                                MathContext.DECIMAL64
                        )
                );

        return numerator.divide(
                denominator,
                2,
                RoundingMode.HALF_UP
        );
    }
}
