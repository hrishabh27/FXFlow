package com.fintech.converter.repository.Dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CurrencyDao {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public CurrencyDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS currencies (" +
                "id SERIAL PRIMARY KEY, " +
                "code VARCHAR(3) NOT NULL UNIQUE, " +
                "name VARCHAR(50) NOT NULL, " +
                "rate DECIMAL(19,6) NOT NULL)";

        try {
            jdbcTemplate.execute(sql);
            System.out.println("Table 'currencies' created successfully");
        } catch (Exception e) {
            System.err.println("Error creating table: " + e.getMessage());
            e.printStackTrace();
        }
    }
}