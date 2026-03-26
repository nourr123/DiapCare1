package com.example.diapcare.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FoodResponse {

    @SerializedName("products")
    public List<Product> products;

    public static class Product {

        @SerializedName("product_name")
        public String productName;

        @SerializedName("nutrition_grades")
        public String nutritionGrade;

        @SerializedName("nutriments")
        public Nutriments nutriments;
    }

    public static class Nutriments {

        @SerializedName("sugars_100g")
        public double sugars;

        @SerializedName("carbohydrates_100g")
        public double carbohydrates;

        @SerializedName("energy-kcal_100g")
        public double calories;

        @SerializedName("fat_100g")
        public double fat;

        @SerializedName("fiber_100g")
        public double fiber;
    }
}