package ru.restaurant.warehouse_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.restaurant.warehouse_service.dto.request.CreateOrderRequest;
import ru.restaurant.warehouse_service.dto.request.OrderItemRequest;
import ru.restaurant.warehouse_service.entity.*;
import ru.restaurant.warehouse_service.exception.InsufficientIngredientsException;
import ru.restaurant.warehouse_service.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final DishRepository dishRepository;
    private final RecipeItemRepository recipeItemRepository;
    private final BatchRepository batchRepository;

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Order order = Order.builder()
                .createdAt(LocalDateTime.now())
                .status("COMPLETED")
                .build();

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemReq : request.getItems()) {
            Dish dish = dishRepository.findById(itemReq.getDishId())
                    .orElseThrow(() -> new IllegalArgumentException("Dish not found: " + itemReq.getDishId()));
            List<RecipeItem> recipe = recipeItemRepository.findByDishId(dish.getId());

            for (RecipeItem ingredient : recipe) {
                BigDecimal requiredQty = ingredient.getQuantity()
                        .multiply(BigDecimal.valueOf(itemReq.getQuantity()));
                List<Batch> batches = batchRepository.findValidBatchesByProductIdOrderByExpirationDate(
                        ingredient.getProduct().getId(), LocalDate.now());

                BigDecimal availableQty = batches.stream()
                        .map(Batch::getQuantity)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                if (availableQty.compareTo(requiredQty) < 0) {
                    throw new InsufficientIngredientsException(
                            String.format("Not enough %s for dish %s. Required: %s, Available: %s",
                                    ingredient.getProduct().getName(), dish.getName(), requiredQty, availableQty)
                    );
                }
                BigDecimal remainingToDeduct = requiredQty;
                for (Batch batch : batches) {
                    if (remainingToDeduct.compareTo(BigDecimal.ZERO) <= 0) break;

                    BigDecimal availableInBatch = batch.getQuantity();
                    BigDecimal deductAmount = availableInBatch.min(remainingToDeduct);

                    batch.setQuantity(availableInBatch.subtract(deductAmount));
                    batchRepository.save(batch);

                    remainingToDeduct = remainingToDeduct.subtract(deductAmount);
                }
            }
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .dish(dish)
                    .quantity(itemReq.getQuantity())
                    .build();
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        return orderRepository.save(order);
    }
}