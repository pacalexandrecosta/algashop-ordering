package com.algaworks.algashop.ordering.domain.model.entity;

import com.algaworks.algashop.ordering.domain.model.exception.ItemNotInShoppingCartException;
import com.algaworks.algashop.ordering.domain.model.exception.ProductNotInShoppingCartException;
import com.algaworks.algashop.ordering.domain.model.valueobject.Money;
import com.algaworks.algashop.ordering.domain.model.valueobject.Product;
import com.algaworks.algashop.ordering.domain.model.valueobject.Quantity;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.ShoppingCartId;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.ShoppingCartItemId;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

public class ShoppingCart {

    private ShoppingCartId id;
    private CustomerId customerId;
    private Money totalAmount;
    private Quantity totalItems;
    private OffsetDateTime createdAt;
    private Set<ShoppingCartItem> items;


    @Builder(builderClassName = "ExistingShoppingCart", builderMethodName = "existing")
    private ShoppingCart(ShoppingCartId id,
                         CustomerId customerId,
                         Money totalAmount,
                         Quantity totalItems,
                         OffsetDateTime createdAt,
                         Set<ShoppingCartItem> items) {
        this.setId(id);
        this.setCustomerId(customerId);
        this.setTotalAmount(totalAmount);
        this.setTotalItems(totalItems);
        this.setCreatedAt(createdAt);
        this.setItems(items);
    }

    // Factory estático para criar novo carrinho vazio (ID gerado, totais zerados, data atual).
    public static ShoppingCart startShopping(CustomerId customerId) {
        return new ShoppingCart(
                new ShoppingCartId(),
                customerId,
                Money.ZERO,
                Quantity.ZERO,
                OffsetDateTime.now(),
                new HashSet<>()
        );
    }

    public ShoppingCartId id() {
        return id;
    }

    private void setId(ShoppingCartId id) {
        this.id = id;
    }

    public CustomerId customerId() {
        return customerId;
    }

    private void setCustomerId(CustomerId customerId) {
        this.customerId = customerId;
    }

    public Money totalAmount() {
        return totalAmount;
    }

    private void setTotalAmount(Money totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Quantity totalItems() {
        return totalItems;
    }

    private void setTotalItems(Quantity totalItems) {
        Objects.requireNonNull(totalItems);
        this.totalItems = totalItems;
    }

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    private void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Set<ShoppingCartItem> items() {
        return items;
    }

    private void setItems(Set<ShoppingCartItem> items) {
        this.items = items;
    }

    public void empty() {
        this.setItems(Set.of());
        this.recalculateTotals();
    }

    public void addItem(Product product, Quantity quantity) {
        Objects.requireNonNull(product);
        Objects.requireNonNull(quantity);

        product.checkOutOfStock();
        var shoppingCartItem = ShoppingCartItem
                .brandNew()
                .shoppingCartId(this.id()).
                productId(product.id()).
                productName(product.name()).
                price(product.price()).
                quantity(quantity).
                available(product.inStock())
                .build();

        Consumer<ShoppingCartItem> atualizarItemExistente = i -> {
            i.changeQuantity(i.quantity().add(quantity));
            i.refresh(product);
        };


        Runnable acrescentarNovoItem = () -> this.items.add(shoppingCartItem);
        this.
                items.
                stream()
                .filter(i -> i.productId().equals(product.id()))
                .findFirst()
                // se presente apenas atualizar a quantidade
                // se ausente adicione
                .ifPresentOrElse(atualizarItemExistente, acrescentarNovoItem);

        this.recalculateTotals();

    }

    public void removeItem(Product product) {
        Objects.requireNonNull(product);
        var shoppingCartItem = findItem(product.id());
        this.items.remove(shoppingCartItem);
        this.recalculateTotals();
    }

    public void removeItem(ShoppingCartItemId shoppingCartItemId) {
        Objects.requireNonNull(shoppingCartItemId);
        var shoppingCartItem = findItem(shoppingCartItemId);
        this.items.remove(shoppingCartItem);
        this.recalculateTotals();
    }

    public void refreshItem(Product product) {
        Objects.requireNonNull(product);
        var shoppingCartItem = findItem(product.id());
        shoppingCartItem.refresh(product);
        this.recalculateTotals();
    }

    public void changeItemQuantity(ShoppingCartItemId shoppingCartItemId, Quantity quantity) {
        Objects.requireNonNull(shoppingCartItemId);
        Objects.requireNonNull(quantity);
        ShoppingCartItem shoppingCartItem = this.findItem(shoppingCartItemId);
        shoppingCartItem.changeQuantity(quantity);

        this.recalculateTotals();
    }

    public ShoppingCartItem findItem(ShoppingCartItemId shoppingCartItemId) {
        Objects.requireNonNull(shoppingCartItemId);
        return this.items()
                .stream()
                .filter(i -> i.id().equals(shoppingCartItemId))
                .findFirst()
                .orElseThrow(() -> new ItemNotInShoppingCartException(shoppingCartItemId, this.id()));

    }


    public ShoppingCartItem findItem(ProductId productId) {
        Objects.requireNonNull(productId);
        return this.items()
                .stream()
                .filter(i -> i.productId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ProductNotInShoppingCartException(productId, this.id()));
    }

    private void recalculateTotals() {
        BigDecimal totalAmount = items.stream()
                .map(i -> i.totalAmount().value())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Integer totalItems = items.stream()
                .map(i -> i.quantity().value())
                .reduce(0, Integer::sum);

        this.totalAmount = new Money(totalAmount);
        this.totalItems = new Quantity(totalItems);
    }

    public Boolean containsUnavailableItems() {
        return items.stream().anyMatch(i -> !i.isAvailable());
    }

    public Boolean isEmpty() {
        return this.items().isEmpty();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ShoppingCart)) {
            return false;
        }

        var comp = (ShoppingCart) obj;
        return Objects.equals(this.id(), comp.id());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
