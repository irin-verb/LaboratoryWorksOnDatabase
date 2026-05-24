package ru.rgrtu.confectionery.data;

public class MostActiveCashier {
    private String subname;
    private String name;
    private String phoneNumber;

    private long orderCount;

    public MostActiveCashier(String parName, String parSubname, String parPhone, long parOrderCount) {
        name = parName;
        subname = parSubname;
        phoneNumber = parPhone;
        orderCount = parOrderCount;
    }

    public String getSubname() {
        return subname;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Long getOrderCount() {
        return orderCount;
    }
}
