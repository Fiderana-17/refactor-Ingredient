package com.example.refactoringredient.Repository;

import com.example.refactoringredient.entity.*;
import com.example.refactoringredient.Config.DataSource;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DishRepository {

    private final DataSource dataSource;

    public DishRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // d) GET /dishes
    public List<Dish> findAll() {

        List<Dish> list = new ArrayList<>();

        try (Connection conn = dataSource.getConnection()) {

            ResultSet rs = conn.createStatement().executeQuery("""
                SELECT id, name, dish_type, selling_price
                FROM dish
            """);

            while (rs.next()) {
                Dish d = new Dish();
                d.setId(rs.getInt("id"));
                d.setName(rs.getString("name"));
                d.setDishType(DishTypeEnum.valueOf(rs.getString("dish_type")));
                d.setPrice(rs.getDouble("selling_price"));

                d.setDishIngredientList(findIngredientsByDishId(conn, d.getId()));

                list.add(d);
            }

            return list;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // récupérer ingrédients d’un dish
    private List<DishIngredient> findIngredientsByDishId(Connection conn, Integer dishId) {

        List<DishIngredient> list = new ArrayList<>();

        try {

            PreparedStatement ps = conn.prepareStatement("""
                SELECT di.quantity_required, di.unit,
                       i.id, i.name, i.price, i.category
                FROM dishingredient di
                JOIN ingredient i ON di.id_ingredient = i.id
                WHERE di.id_dish = ?
            """);

            ps.setInt(1, dishId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Ingredient ing = new Ingredient();
                ing.setId(rs.getInt("id"));
                ing.setName(rs.getString("name"));
                ing.setPrice(rs.getDouble("price"));
                ing.setCategory(CategoryEnum.valueOf(rs.getString("category")));

                DishIngredient di = new DishIngredient();
                di.setIngredient(ing);
                di.setQuantity_required(rs.getDouble("quantity_required"));
                di.setUnit(UnitType.valueOf(rs.getString("unit")));

                list.add(di);
            }

            return list;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // e) UPDATE ingrédients d’un dish
    public void updateDishIngredients(Integer dishId, List<Ingredient> ingredients) {

        try (Connection conn = dataSource.getConnection()) {

            // supprimer anciens
            PreparedStatement delete = conn.prepareStatement("""
                DELETE FROM dishingredient WHERE id_dish = ?
            """);
            delete.setInt(1, dishId);
            delete.executeUpdate();

            // ajouter nouveaux
            PreparedStatement insert = conn.prepareStatement("""
                INSERT INTO dishingredient(id_dish, id_ingredient, quantity_required, unit)
                VALUES (?, ?, 1, 'PCS')
            """);

            for (Ingredient i : ingredients) {
                insert.setInt(1, dishId);
                insert.setInt(2, i.getId());
                insert.addBatch();
            }

            insert.executeBatch();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean exists(Integer id) {
        try (Connection conn = dataSource.getConnection()) {

            PreparedStatement ps = conn.prepareStatement("""
                SELECT id FROM dish WHERE id = ?
            """);

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public List<Ingredient> findIngredientsByDishIdWithFilter(
            Integer dishId,
            String name,
            Double price
    ) {

        List<Ingredient> list = new ArrayList<>();

        try (Connection conn = dataSource.getConnection()) {

            String sql = """
            SELECT i.id, i.name, i.price, i.category
            FROM dishingredient di
            JOIN ingredient i ON di.id_ingredient = i.id
            WHERE di.id_dish = ?
        """;

            if (name != null) {
                sql += " AND i.name ILIKE ?";
            }

            if (price != null) {
                sql += " AND i.price BETWEEN ? AND ?";
            }

            PreparedStatement ps = conn.prepareStatement(sql);

            int index = 1;
            ps.setInt(index++, dishId);

            if (name != null) {
                ps.setString(index++, "%" + name + "%");
            }

            if (price != null) {
                ps.setDouble(index++, price - 50);
                ps.setDouble(index++, price + 50);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Ingredient i = new Ingredient();
                i.setId(rs.getInt("id"));
                i.setName(rs.getString("name"));
                i.setPrice(rs.getDouble("price"));
                i.setCategory(CategoryEnum.valueOf(rs.getString("category")));

                list.add(i);
            }

            return list;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}