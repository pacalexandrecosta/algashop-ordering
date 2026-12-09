package com.algaworks.algashop.ordering.domain.model.exception;

import com.algaworks.algashop.ordering.domain.model.valueobject.id.ShoppingCartId;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.ShoppingCartItemId;

public class ItemNotInShoppingCartException extends DomainException {

    public ItemNotInShoppingCartException(ShoppingCartItemId shoppingCartItemId, ShoppingCartId shoppingCartId) {
        super(String.format(ErrorMessages.ERROR_ITEM_DOES_NOT_EXIST_IN_SHOPPING_CART, shoppingCartItemId, shoppingCartId));
    }

}
