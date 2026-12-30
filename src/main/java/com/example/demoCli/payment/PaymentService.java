package com.example.demoCli.payment;

import com.example.demoCli.order.Order;
import com.example.demoCli.order.OrderRepository;
import com.example.demoCli.order.OrderStatus;
import com.example.demoCli.table.RestaurantTable;
import com.example.demoCli.table.RestaurantTableRepository;
import com.example.demoCli.table.TableStatus;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final RestaurantTableRepository tableRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            RestaurantTableRepository tableRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public PaymentResponse createPayment(Long orderId, CreatePaymentRequest request) {
        if (request == null) {
            throw badRequest("Payment request is required");
        }

        Order order = findOrder(orderId);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw badRequest("Cannot pay a cancelled order");
        }
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw badRequest("Order is already completed");
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw badRequest("Payment amount must be greater than zero");
        }
        if (request.paymentMethod() == null) {
            throw badRequest("Payment method is required");
        }

        BigDecimal paidAmount = paymentRepository.sumAmountByOrderId(orderId);
        BigDecimal remainingAmount = order.getTotal().subtract(paidAmount);
        if (request.amount().compareTo(remainingAmount) > 0) {
            throw badRequest("Payment amount exceeds the remaining balance");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(request.amount());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setReference(normalizeOptionalText(request.reference()));

        Payment savedPayment = paymentRepository.save(payment);
        BigDecimal newPaidAmount = paidAmount.add(request.amount());

        if (newPaidAmount.compareTo(order.getTotal()) >= 0) {
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);
            releaseTable(order.getTable());
        }

        return PaymentResponse.from(savedPayment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPayments(Long orderId) {
        findOrder(orderId);
        return paymentRepository.findByOrderId(orderId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    private void releaseTable(RestaurantTable table) {
        boolean hasActiveOrder = orderRepository.existsByTableIdAndStatusIn(
                table.getId(),
                List.of(
                        OrderStatus.PENDING,
                        OrderStatus.CONFIRMED,
                        OrderStatus.PREPARING,
                        OrderStatus.READY));
        table.setStatus(hasActiveOrder ? TableStatus.OCCUPIED : TableStatus.AVAILABLE);
        table.markUpdated();
        tableRepository.save(table);
    }

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found: " + id));
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
