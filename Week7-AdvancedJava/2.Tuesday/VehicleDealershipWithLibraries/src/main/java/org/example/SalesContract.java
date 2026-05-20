package org.example;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class SalesContract extends Contract {

    private boolean finance;

    public SalesContract(
            String date,
            String customerName,
            String customerEmail,
            Vehicle vehicleSold,
            boolean finance
    ) {

        super(
                date,
                customerName,
                customerEmail,
                vehicleSold
        );

        this.finance = finance;
    }

    public BigDecimal getSalesTaxAmount() {

        return getVehicleSold()
                .getPrice()
                .multiply(
                        new BigDecimal("0.05")
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    public BigDecimal getRecordingFee() {

        return new BigDecimal("100");
    }

    public BigDecimal getProcessingFee() {

        if (
                getVehicleSold()
                        .getPrice()
                        .compareTo(
                                new BigDecimal("10000")
                        ) < 0
        ) {

            return new BigDecimal("295");
        }

        return new BigDecimal("495");
    }

    @Override
    public BigDecimal getTotalPrice() {

        return getVehicleSold()
                .getPrice()
                .add(
                        getSalesTaxAmount()
                )
                .add(
                        getRecordingFee()
                )
                .add(
                        getProcessingFee()
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    @Override
    public BigDecimal getMonthlyPayment() {

        if (!finance) {

            return BigDecimal.ZERO;
        }

        BigDecimal total =
                getTotalPrice();

        BigDecimal annualRate;
        int months;

        if (
                total.compareTo(
                        new BigDecimal("10000")
                ) >= 0
        ) {

            annualRate =
                    new BigDecimal(
                            "0.0425"
                    );

            months = 48;

        } else {

            annualRate =
                    new BigDecimal(
                            "0.0525"
                    );

            months = 24;
        }

        BigDecimal monthlyRate =
                annualRate.divide(
                        new BigDecimal("12"),
                        10,
                        RoundingMode.HALF_UP
                );

        BigDecimal numerator =
                total.multiply(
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

    public boolean isFinance() {
        return finance;
    }

    public void setFinance(
            boolean finance
    ) {

        this.finance = finance;
    }
}