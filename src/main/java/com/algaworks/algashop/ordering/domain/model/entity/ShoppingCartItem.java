package com.algaworks.algashop.ordering.domain.model.entity;

import com.algaworks.algashop.ordering.domain.model.exception.InvalidShoppingCartItemProductException;
import com.algaworks.algashop.ordering.domain.model.exception.ShoppingCartItemQuantityCannotBeChange;
import com.algaworks.algashop.ordering.domain.model.valueobject.Money;
import com.algaworks.algashop.ordering.domain.model.valueobject.Product;
import com.algaworks.algashop.ordering.domain.model.valueobject.ProductName;
import com.algaworks.algashop.ordering.domain.model.valueobject.Quantity;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.ShoppingCartId;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.ShoppingCartItemId;
import lombok.Builder;

import java.util.Objects;

public class ShoppingCartItem implements AggregateRoot<ShoppingCartItemId> {
    private ShoppingCartItemId id;
    private ShoppingCartId shoppingCartId;
    private ProductId productId;
    private ProductName productName;
    private Money price;
    private Money totalAmount;

    private Quantity quantity;
    private Boolean isAvailable;

    @Builder(builderClassName = "ExistingShoppingCartItem", builderMethodName = "existing")
    public ShoppingCartItem(ShoppingCartItemId id,
                            ShoppingCartId shoppingCartId,
                            ProductId productId,
                            ProductName productName,
                            Money price,
                            Quantity quantity,
                            Boolean available,
                            Money totalAmount) {
        this.setId(id);
        this.setShoppingCartId(shoppingCartId);
        this.setProductId(productId);
        this.setProductName(productName);
        this.setPrice(price);
        this.setQuantity(quantity);
        this.setAvailable(available);
        this.setTotalAmount(totalAmount);
    }


    @Builder(builderClassName = "BrandNewShoppingCartItem", builderMethodName = "brandNew")
    public ShoppingCartItem(ShoppingCartId shoppingCartId,
                            ProductId productId,
                            ProductName productName,
                            Money price,
                            Quantity quantity,
                            Boolean available) {
        this(new ShoppingCartItemId(), shoppingCartId, productId, productName, price, quantity, available, Money.ZERO);
        this.recalculateTotals();
    }

    public ProductId productId() {
        return productId;
    }

    public ShoppingCartItemId id() {
        return id;
    }

    public ProductName productName() {
        return productName;
    }

    public Money price() {
        return price;
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public Quantity quantity() {
        return quantity;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    private void setAvailable(Boolean available) {
        Objects.requireNonNull(available);
        isAvailable = available;
    }

    private void setTotalAmount(Money totalAmount) {
        Objects.requireNonNull(totalAmount);
        this.totalAmount = totalAmount;
    }

    private void setPrice(Money price) {
        Objects.requireNonNull(price);
        this.price = price;
    }

    private void setId(ShoppingCartItemId id) {
        Objects.requireNonNull(id);
        this.id = id;
    }

    private void setShoppingCartId(ShoppingCartId shoppingCartId) {
        Objects.requireNonNull(shoppingCartId);
        this.shoppingCartId = shoppingCartId;
    }

    private void setProductId(ProductId productId) {
        Objects.requireNonNull(productId);
        this.productId = productId;
    }

    private void setProductName(ProductName productName) {
        Objects.requireNonNull(productName);
        this.productName = productName;
    }

    private void setQuantity(Quantity quantity) {
        Objects.requireNonNull(quantity);
        if (Quantity.ZERO.equals(quantity)) {
            throw new ShoppingCartItemQuantityCannotBeChange(productId);
        }
        this.quantity = quantity;
    }

    public void refresh(Product product) {
        Objects.requireNonNull(product);
        Objects.requireNonNull(product.id());

        if (!product.id().equals(this.productId())) {
            throw new InvalidShoppingCartItemProductException(this.id(), this.productId());
        }

        this.productName = product.name();
        this.price = product.price();
        this.isAvailable = product.inStock();
        this.recalculateTotals();

    }

    public void changeQuantity(Quantity quantity) {
        this.setQuantity(quantity);
        this.recalculateTotals();
    }

    public void recalculateTotals() {
        this.totalAmount = price.multiply(quantity);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ShoppingCartItemId)) {
            return false;
        }
        var comp = (ShoppingCartItem) obj;
        return Objects.equals(this.id(), comp.id());
    }


    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
