package com.algaworks.algashop.ordering.domain.model.exception;

import com.algaworks.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.ShoppingCartId;

public class ProductNotInShoppingCartException extends DomainException {

    public ProductNotInShoppingCartException(ProductId productId, ShoppingCartId shoppingCartId) {
        super(String.format(ErrorMessages.ERROR_PRODUCT_DOES_NOT_EXIST_IN_SHOPPING_CART, productId, shoppingCartId));
    }

}
