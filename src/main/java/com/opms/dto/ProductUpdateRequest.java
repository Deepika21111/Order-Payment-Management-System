package com.opms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProductUpdateRequest {

    @NotBlank
    private String name;

    @NotNull
    @Min(1)
    private Double price;

    private String description;

    public String getName() { return name; }
    public Double getPrice() { return price; }
    public String getDescription() { return description; }

    public void setName(String name) { this.name = name; }
    public void setPrice(Double price) { this.price = price; }
    public void setDescription(String description) { this.description = description; }
}
