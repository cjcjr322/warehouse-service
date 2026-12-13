package ru.restaurant.warehouse_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.restaurant.warehouse_service.dto.request.CreateDishRequest;
import ru.restaurant.warehouse_service.dto.request.CreateProductRequest;
import ru.restaurant.warehouse_service.dto.request.RecipeItemRequest;
import ru.restaurant.warehouse_service.entity.Dish;
import ru.restaurant.warehouse_service.entity.Product;
import ru.restaurant.warehouse_service.entity.RecipeItem;
import ru.restaurant.warehouse_service.repository.DishRepository;
import ru.restaurant.warehouse_service.repository.ProductRepository;
import ru.restaurant.warehouse_service.repository.RecipeItemRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;
    private final DishRepository dishRepository;
    private final RecipeItemRepository recipeItemRepository;

    @Transactional
    public Product createProduct(CreateProductRequest request) {
        Product product = Product.builder()
                .name(request.getName())
                .build();
        return productRepository.save(product);
    }

    @Transactional
    public Dish createDish(CreateDishRequest request) {
        Dish dish = Dish.builder()
                .name(request.getName())
                .build();
        dish = dishRepository.save(dish);

        List<RecipeItem> recipeItems = new ArrayList<>();
        for (RecipeItemRequest itemReq : request.getIngredients()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + itemReq.getProductId()));

            RecipeItem recipeItem = RecipeItem.builder()
                    .dish(dish)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .build();
            recipeItems.add(recipeItem);
        }
        recipeItemRepository.saveAll(recipeItems);

        return dish;
    }
}