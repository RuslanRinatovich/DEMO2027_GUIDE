package com.orderapp.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Сущность, отображающая таблицу заказов customer_orders из базы данных.
 */
@Entity
@Table(name = "customer_orders")
public class Order {

    @Id
    private Long id;

    @Column(name = "order_number")
    private String orderNumber;

    @Column(name = "order_date")
    private LocalDate orderDate;

    @Column(name = "organization_customer_id")
    private Integer customerId;

    @Column(name = "organization_executor_id")
    private Integer executorId;

    // Пустой конструктор обязателен для корректной работы JPA/Hibernate
    public Order() {}

    // Геттеры
    public Long getId() { return id; }
    public String getOrderNumber() { return orderNumber; }
    public LocalDate getOrderDate() { return orderDate; }
    public Integer getCustomerId() { return customerId; }
    public Integer getExecutorId() { return executorId; }

    // Сеттеры
    public void setId(Long id) { this.id = id; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public void setExecutorId(Integer executorId) { this.executorId = executorId; }
}