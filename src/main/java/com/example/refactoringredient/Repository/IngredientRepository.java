package com.example.refactoringredient.Repository;

import com.example.refactoringredient.entity.*;
import com.example.refactoringredient.Config.DataSource;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Repository
public class IngredientRepository {

    private final DataSource dataSource;

    public IngredientRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // GET ALL
    public List<Ingredient> findAll() {

        List<Ingredient> list = new ArrayList<>();

        try (Connection conn = dataSource.getConnection()) {

            ResultSet rs = conn.createStatement()
                    .executeQuery("SELECT * FROM ingredient");

            while (rs.next()) {
                Ingredient i = new Ingredient();
                i.setId(rs.getInt("id"));
                i.setName(rs.getString("name"));
                i.setCategory(CategoryEnum.valueOf(rs.getString("category")));
                i.setPrice(rs.getDouble("price"));

                list.add(i);
            }

            return list;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // GET BY ID
    public Ingredient findById(Integer id) {

        try (Connection conn = dataSource.getConnection()) {

            PreparedStatement ps = conn.prepareStatement("""
                SELECT id, name, category, price
                FROM ingredient
                WHERE id = ?
            """);

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                return null;
            }

            Ingredient i = new Ingredient();
            i.setId(rs.getInt("id"));
            i.setName(rs.getString("name"));
            i.setCategory(CategoryEnum.valueOf(rs.getString("category")));
            i.setPrice(rs.getDouble("price"));

            return i;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // STOCK
    public StockValue getStockAt(Instant at, Integer id) {

        try (Connection conn = dataSource.getConnection()) {

            PreparedStatement ps = conn.prepareStatement("""
                SELECT unit,
                SUM(
                    CASE 
                        WHEN type='IN' THEN quantity 
                        ELSE -quantity 
                    END
                ) AS total
                FROM stockmovement
                WHERE id_ingredient = ?
                AND creation_datetime <= ?
                GROUP BY unit
            """);

            ps.setInt(1, id);
            ps.setTimestamp(2, Timestamp.from(at));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                StockValue stock = new StockValue();
                stock.setQuantity(rs.getDouble("total"));
                stock.setUnit(UnitType.valueOf(rs.getString("unit")));
                return stock;
            }

            // aucun stock
            StockValue empty = new StockValue();
            empty.setQuantity(0.0);
            empty.setUnit(UnitType.PCS);
            return empty;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}