package com.example.gazapos.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface InvoiceItemDao {
    @Insert
    void insertAll(List<InvoiceItem> items);

    @Insert
    long insert(InvoiceItem item);

    @Delete
    void delete(InvoiceItem item);

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    List<InvoiceItem> getByInvoice(int invoiceId);
}