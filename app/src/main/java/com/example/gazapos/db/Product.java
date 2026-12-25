package com.example.gazapos.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "products",
        foreignKeys = @ForeignKey(
                entity = Category.class,
                parentColumns = "id",
                childColumns = "categoryId",
                onDelete = ForeignKey.RESTRICT
        ))
public class Product {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int categoryId;

    @NonNull
    public String name;

    public String code;
    public double buyPrice;
    public double sellPrice;
    public double quantity;

    @NonNull
    public String unit;

    public double minStock;
    public boolean isActive;

    public Product(int categoryId, @NonNull String name, String code,
                   double buyPrice, double sellPrice, double quantity,
                   @NonNull String unit, double minStock, boolean isActive) {
        this.categoryId = categoryId;
        this.name = name;
        this.code = code;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.quantity = quantity;
        this.unit = unit;
        this.minStock = minStock;
        this.isActive = isActive;
    }
}