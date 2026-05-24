package ru.rgrtu.confectionery.data;


public class Product {

    private Long productId;
    private Long categoryId;
    private String name;
    private String description;
    private Integer nutritionValue;
    private Double currentPrice;

    public Product() {
    }

    public Product(
            Long productId,
            Long categoryId,
            String name,
            String description,
            Integer nutritionValue,
            Double currentPrice
    ) {
        this.productId = productId;
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.nutritionValue = nutritionValue;
        this.currentPrice = currentPrice;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public Integer getNutritionValue() {
        return nutritionValue;
    }

    public void setNutritionValue(Integer nutritionValue) {
        this.nutritionValue = nutritionValue;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
