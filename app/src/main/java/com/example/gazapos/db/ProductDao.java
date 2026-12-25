package com.example.gazapos.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ProductDao {
    @Insert
    long insert(Product product);

    @Update
    void update(Product product);

    @Delete
    void delete(Product product);

    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY name ASC")
    List<Product> getAllActive();

    @Query("SELECT * FROM products WHERE categoryId = :categoryId AND isActive = 1")
    List<Product> getByCategory(int categoryId);

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Product getById(int id);
}