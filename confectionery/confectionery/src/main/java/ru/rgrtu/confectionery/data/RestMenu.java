package ru.rgrtu.confectionery.data;

import java.util.List;

public class RestMenu {

    private String address;
    private List<MenuItem> menu;

    public RestMenu(String address, List<MenuItem> menu) {
        this.address = address;
        this.menu = menu;
    }

    public String getAddress() {
        return address;
    }

    public List<MenuItem> getMenu() {
        return menu;
    }
}