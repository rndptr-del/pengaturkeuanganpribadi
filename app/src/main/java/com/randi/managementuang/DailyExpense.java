package com.randi.managementuang;

public class DailyExpense {
    private String date;
    private double total;

    public DailyExpense() {}

    public DailyExpense(String date, double total) {
        this.date = date;
        this.total = total;
    }

    public String getDate() {
        return date;
    }

    public double getTotal() {
        return total;
    }
}
