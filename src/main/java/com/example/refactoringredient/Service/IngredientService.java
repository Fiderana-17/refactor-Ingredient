package com.example.refactoringredient.Service;

import com.example.refactoringredient.entity.*;
import com.example.refactoringredient.Repository.IngredientRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class IngredientService {

    private final IngredientRepository repo;

    public IngredientService(IngredientRepository repo) {
        this.repo = repo;
    }

    public List<Ingredient> getAll() {
        return repo.findAll();
    }

    public Ingredient getById(Integer id) {
        Ingredient i = repo.findById(id);

        if (i == null) {
            throw new RuntimeException("Ingredient.id=" + id + " is not found");
        }

        return i;
    }

    public StockValue getStock(Integer id, Instant at) {
        return repo.getStockAt(at, id);
    }
}