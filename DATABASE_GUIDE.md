# Hướng dẫn sử dụng Database

## Cấu trúc Database

### Entities (Bảng)
1. **Category** - Danh mục sản phẩm
   - id, name, description, imageRes

2. **Product** - Sản phẩm
   - id, name, description, price, oldPrice, imageRes, rating, discountPercent, categoryId, stock

3. **Order** - Đơn hàng
   - id, orderId, customerName, customerPhone, customerEmail, customerAddress, note, paymentMethod, subtotal, shippingFee, total, orderDate, status

4. **OrderItem** - Chi tiết đơn hàng
   - id, orderId, productId, productName, productPrice, quantity, subtotal

## Cách sử dụng

### 1. Truy cập Database trong Activity/Fragment

```kotlin
val app = requireActivity().application as SpaLabApplication
val productRepository = app.productRepository
val categoryRepository = app.categoryRepository
val orderRepository = app.orderRepository
```

### 2. Sử dụng ViewModel (Khuyến nghị)

```kotlin
val orderViewModel = ViewModelProvider(this)[OrderViewModel::class.java]

// Lấy tất cả đơn hàng
orderViewModel.allOrders.observe(viewLifecycleOwner) { orders ->
    // Cập nhật UI với danh sách orders
}

// Tạo đơn hàng mới
orderViewModel.createOrder(
    orderId = "SP123456",
    customerName = "Nguyễn Văn A",
    customerPhone = "0123456789",
    customerEmail = "email@example.com",
    customerAddress = "123 Đường ABC",
    note = "Ghi chú",
    paymentMethod = "COD",
    cartItems = cartItems
) { orderDbId ->
    // Xử lý sau khi tạo đơn thành công
}
```

### 3. Dữ liệu mẫu

Database tự động tạo dữ liệu mẫu khi khởi tạo lần đầu:
- 5 categories
- 6 products

## Xem lịch sử đơn hàng

Thêm button trong UI và gọi:
```kotlin
(activity as? MainActivity)?.navigateToOrderHistory()
```
