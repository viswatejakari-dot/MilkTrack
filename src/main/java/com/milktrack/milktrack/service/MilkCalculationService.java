
package com.milktrack.milktrack.service;

import org.springframework.stereotype.Service;

@Service
public class MilkCalculationService {

    private final double baseFat = 10.0;
    private final double baseRate = 87.00;

    public double calculateRate(double fat) {
        return (fat / baseFat) * baseRate;
    }

    public double calculateTotal(double litres, double rate) {
        return litres * rate;
    }
}
