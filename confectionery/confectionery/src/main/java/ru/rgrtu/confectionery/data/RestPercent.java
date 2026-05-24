package ru.rgrtu.confectionery.data;

public class RestPercent {

    private Long restaurantId;
    private Integer percent;

    public RestPercent(Long restaurantId, Integer percent) {
        this.restaurantId = restaurantId;
        this.percent = percent;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public Integer getPercent() {
        return percent;
    }
}