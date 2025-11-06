package com.example.shoppingapplicationbeckend.exception;

/**
 * Exception thrown when there's insufficient inventory for an order
 */
public class NotEnoughInventoryException extends RuntimeException {
    
    public NotEnoughInventoryException(String message) {
        super(message);
    }
    
    public NotEnoughInventoryException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public NotEnoughInventoryException(Long productId, int requestedQuantity, int availableStock) {
        super(String.format("Not enough inventory for product ID %d: requested %d, available %d", 
              productId, requestedQuantity, availableStock));
    }
}