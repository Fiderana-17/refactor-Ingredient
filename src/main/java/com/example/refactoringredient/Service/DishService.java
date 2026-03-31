package com.example.refactoringredient.Service;

import com.example.refactoringredient.entity.*;
import com.example.refactoringredient.Repository.DishRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishService {

    private final DishRepository repo;

    public DishService(DishRepository repo) {
        this.repo = repo;
    }

    public List<Dish> getAll() {
        return repo.findAll();
    }

    public void updateIngredients(Integer id, List<Ingredient> ingredients) {

        if (!repo.exists(id)) {
            throw new RuntimeException("Dish.id=" + id + " is not found");
        }

        repo.updateDishIngredients(id, ingredients);
    }


    public List<Ingredient> getIngredientsWithFilter(
            Integer id,
            String name,
            Double price
    ) {

        if (!repo.exists(id)) {
            throw new RuntimeException("Dish.id=" + id + " is not found");
        }

        return repo.findIngredientsByDishIdWithFilter(id, name, price);
    }
}