package ru.restaurant.warehouse_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.restaurant.warehouse_service.dto.response.HotOfferResponse;
import ru.restaurant.warehouse_service.entity.Batch;
import ru.restaurant.warehouse_service.entity.Dish;
import ru.restaurant.warehouse_service.entity.RecipeItem;
import ru.restaurant.warehouse_service.repository.BatchRepository;
import ru.restaurant.warehouse_service.repository.DishRepository;
import ru.restaurant.warehouse_service.repository.RecipeItemRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotOfferService {

    private final BatchRepository batchRepository;
    private final DishRepository dishRepository;
    private final RecipeItemRepository recipeItemRepository;

    @Transactional(readOnly = true)
    public List<HotOfferResponse> getHotOffers() {
        LocalDate today = LocalDate.now();
        LocalDate deadline = today.plusDays(3);

        List<Batch> expiringBatches = batchRepository.findExpiringBatches(today, deadline);
        if (expiringBatches.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> expiringProductIds = expiringBatches.stream()
                .map(b -> b.getProduct().getId())
                .collect(Collectors.toSet());

        List<Dish> allDishes = dishRepository.findAll();
        List<HotOfferResponse> offers = new ArrayList<>();

        for (Dish dish : allDishes) {
            List<RecipeItem> recipe = recipeItemRepository.findByDishId(dish.getId());

            int score = 0;
            List<String> reasons = new ArrayList<>();
            Set<String> expiringIngredientNames = new HashSet<>();

            for (RecipeItem ingredient : recipe) {
                if (expiringProductIds.contains(ingredient.getProduct().getId())) {
                    Batch mostExpiring = expiringBatches.stream()
                            .filter(b -> b.getProduct().getId().equals(ingredient.getProduct().getId()))
                            .min(Comparator.comparing(Batch::getExpirationDate))
                            .orElse(null);

                    if (mostExpiring != null) {
                        long daysLeft = ChronoUnit.DAYS.between(today, mostExpiring.getExpirationDate());

                        if (daysLeft <= 1) {
                            score += 100;
                            reasons.add("Продукт " + ingredient.getProduct().getName() + " истекает сегодня/завтра!");
                        } else {
                            score += 50;
                            reasons.add("Продукт " + ingredient.getProduct().getName() + " истекает через " + daysLeft + " дн.");
                        }
                        expiringIngredientNames.add(ingredient.getProduct().getName());
                    }
                }
            }

            if (score > 0) {
                offers.add(HotOfferResponse.builder()
                        .dishId(dish.getId())
                        .dishName(dish.getName())
                        .priorityScore(score)
                        .reason(String.join(". ", reasons))
                        .expiringIngredients(new ArrayList<>(expiringIngredientNames))
                        .build());
            }
        }

        offers.sort(Comparator.comparingInt(HotOfferResponse::getPriorityScore).reversed());
        return offers;
    }
}