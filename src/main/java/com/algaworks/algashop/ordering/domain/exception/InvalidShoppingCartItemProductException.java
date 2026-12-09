package com.algaworks.algashop.ordering.domain.exception;

import com.algaworks.algashop.ordering.domain.valueobject.id.ProductId;
import com.algaworks.algashop.ordering.domain.valueobject.id.ShoppingCartItemId;

public class InvalidShoppingCartItemProductException extends DomainException {

    public InvalidShoppingCartItemProductException(ShoppingCartItemId shoppingCartItemId, ProductId productId) {
        var msg = String.format(ErrorMessages.ERROR_INVALID_PRODUCT_SHOPPING_CART, productId, shoppingCartItemId);
        super(msg);
    }
}
