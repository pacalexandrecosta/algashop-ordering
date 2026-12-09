package com.algaworks.algashop.ordering.domain.model.exception;

import com.algaworks.algashop.ordering.domain.model.valueobject.id.ProductId;

public class ShoppingCartItemQuantityCannotBeChange extends DomainException {

    public ShoppingCartItemQuantityCannotBeChange(ProductId productId) {
        super(String.format(ErrorMessages.ERROR_QUANTITY_ITEM_SHOULD_BE_POSITIVE, productId));
    }

}
