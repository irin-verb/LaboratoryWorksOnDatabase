package ru.rgrtu.confectionery.data;

public class RestIncome {

    private String address;
    private double income;

    public RestIncome(String address, double income) {
        this.address = address;
        this.income = income;
    }

    public String getAddress() {
        return address;
    }

    public double getIncome() {
        return income;
    }
}