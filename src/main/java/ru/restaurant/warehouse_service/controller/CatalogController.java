package ru.restaurant.warehouse_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.restaurant.warehouse_service.dto.request.CreateDishRequest;
import ru.restaurant.warehouse_service.dto.request.CreateProductRequest;
import ru.restaurant.warehouse_service.entity.Dish;
import ru.restaurant.warehouse_service.entity.Product;
import ru.restaurant.warehouse_service.service.CatalogService;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@RequestBody CreateProductRequest request) {
        return catalogService.createProduct(request);
    }

    @PostMapping("/dishes")
    @ResponseStatus(HttpStatus.CREATED)
    public Dish createDish(@RequestBody CreateDishRequest request) {
        return catalogService.createDish(request);
    }
}