package com.example.refactoringredient.Controller;


import com.example.refactoringredient.entity.*;
import com.example.refactoringredient.Service.DishService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dishes")
public class DishController {

    private final DishService service;

    public DishController(DishService service) {
        this.service = service;
    }

    // d) GET /dishes
    @GetMapping
    public List<Dish> getAll() {
        return service.getAll();
    }

    // e) PUT /dishes/{id}/ingredients
    @PutMapping("/{id}/ingredients")
    public ResponseEntity<?> updateIngredients(
            @PathVariable Integer id,
            @RequestBody(required = false) List<Ingredient> ingredients
    ) {

        if (ingredients == null) {
            return ResponseEntity.status(400)
                    .body("Request body is required");
        }

        try {
            service.updateIngredients(id, ingredients);
            return ResponseEntity.ok("Updated successfully");
        } catch (Exception e) {
            return ResponseEntity.status(404)
                    .body("Dish.id=" + id + " is not found");
        }
    }


    @GetMapping("/{id}/ingredients")
    public ResponseEntity<?> getIngredients(
            @PathVariable Integer id,
            @RequestParam(required = false) String ingredientName,
            @RequestParam(required = false) Double ingredientPriceAround
    ) {

        try {
            return ResponseEntity.ok(
                    service.getIngredientsWithFilter(
                            id,
                            ingredientName,
                            ingredientPriceAround
                    )
            );
        } catch (Exception e) {
            return ResponseEntity.status(404)
                    .body("Dish.id = " + id + " is not found");
        }
    }
}