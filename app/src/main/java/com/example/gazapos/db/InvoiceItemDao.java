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

    // ===== للتقارير =====

    @Query("SELECT IFNULL(SUM((ii.unitPrice - ii.buyPrice) * ii.quantity), 0) " +
            "FROM invoice_items ii JOIN invoices i ON ii.invoiceId = i.id " +
            "WHERE i.dateTime BETWEEN :start AND :end")
    double sumMargin(long start, long end);

    @Query("SELECT ii.productName AS name, IFNULL(p.unit, '') AS unit, SUM(ii.quantity) AS qty " +
            "FROM invoice_items ii " +
            "JOIN invoices i ON ii.invoiceId = i.id " +
            "LEFT JOIN products p ON ii.productId = p.id " +
            "WHERE i.dateTime BETWEEN :start AND :end " +
            "GROUP BY ii.productId, ii.productName, p.unit " +
            "ORDER BY qty DESC LIMIT 5")
    List<TopProduct> topProducts(long start, long end);
}