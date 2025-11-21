package com.example.exchange;

import com.example.exchange.RateResponse;
public class CurrencyUtil {
    public static double convert(RateResponse rr, String A, String T, double amount) {
        if (A.equalsIgnoreCase(T)) return amount;

        Double rateA = rr.rates.get(A);
        Double rateT = rr.rates.get(T);

        if (rateA == null || rateT == null || rateA == 0) {
            return amount;
        }

        double amountUSD = amount / rateA;
        return amountUSD * rateT;
    }
}
