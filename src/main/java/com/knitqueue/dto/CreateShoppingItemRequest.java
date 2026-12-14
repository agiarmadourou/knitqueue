package com.knitqueue.dto;

public record CreateShoppingItemRequest(
        Integer projectId,
        String description,
        String purchaseUrl,
        boolean isPurchased
) {}
