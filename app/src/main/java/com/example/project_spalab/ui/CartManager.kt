package com.example.project_spalab.ui

object CartManager {
    private val _items = mutableListOf<CartItem>()
    val items: List<CartItem> get() = _items

    fun addItem(item: CartItem) {
        val existing = _items.find {
            if (item.variantId != 0L) it.variantId == item.variantId
            else it.name == item.name && it.flavourName == item.flavourName && it.weightLabel == item.weightLabel
        }
        if (existing != null) {
            existing.quantity += item.quantity
        } else {
            _items.add(item.copy())
        }
    }

    fun removeItem(position: Int) {
        if (position in _items.indices) {
            _items.removeAt(position)
        }
    }

    fun updateQuantity(position: Int, quantity: Int) {
        if (position in _items.indices && quantity > 0) {
            _items[position].quantity = quantity
        }
    }

    fun getTotal(): Double {
        return _items.sumOf { it.subtotal }
    }

    fun getItemCount(): Int {
        return _items.sumOf { it.quantity }
    }

    fun clear() {
        _items.clear()
    }
}
