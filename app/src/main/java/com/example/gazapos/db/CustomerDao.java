package com.example.gazapos.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface CustomerDao {
    @Insert
    long insert(Customer customer);

    @Update
    void update(Customer customer);

    @Delete
    void delete(Customer customer);

    @Query("SELECT * FROM customers ORDER BY name ASC")
    List<Customer> getAll();

    @Query("SELECT * FROM customers WHERE debtBalance > 0 ORDER BY debtBalance DESC")
    List<Customer> getDebtors();

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    Customer getById(int id);
}