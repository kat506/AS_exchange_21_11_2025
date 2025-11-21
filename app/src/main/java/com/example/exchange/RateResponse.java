package com.example.exchange;

import java.util.Map;

public class RateResponse {
    public String result;
    public String base_code;
    public long time_last_update_unix;
    public Map<String, Double> rates;
}
