package com.orderapp.repository;

import com.orderapp.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Репозиторий для выполнения запросов к таблицам заказов, организаций и позиций заказа.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query(value = """
        SELECT 
            o.id,
            o.order_number,
            o.order_date,
            c.name as customer_name,
            c.address as city,
            c.phone,
            COALESCE(SUM(oi.quantity * oi.price_at_sale), 0) as order_sum
        FROM customer_orders o
        JOIN organizations c ON o.organization_customer_id = c.id
        LEFT JOIN order_items oi ON o.id = oi.customer_order_id
        WHERE (:customer IS NULL OR :customer = '' OR c.name = :customer)
        AND (:search IS NULL OR :search = '' OR 
             LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
             LOWER(c.address) LIKE LOWER(CONCAT('%', :search, '%')) OR
             LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR
             CAST(o.order_date AS TEXT) LIKE CONCAT('%', :search, '%'))
        GROUP BY o.id, o.order_number, o.order_date, c.name, c.address, c.phone
        ORDER BY 
            CASE WHEN :sortField = 'customer_name' AND :sortDir = 'asc' THEN c.name END ASC,
            CASE WHEN :sortField = 'customer_name' AND :sortDir = 'desc' THEN c.name END DESC,
            CASE WHEN :sortField = 'city' AND :sortDir = 'asc' THEN c.address END ASC,
            CASE WHEN :sortField = 'city' AND :sortDir = 'desc' THEN c.address END DESC,
            CASE WHEN :sortField = 'order_sum' AND :sortDir = 'asc' THEN COALESCE(SUM(oi.quantity * oi.price_at_sale), 0) END ASC,
            CASE WHEN :sortField = 'order_sum' AND :sortDir = 'desc' THEN COALESCE(SUM(oi.quantity * oi.price_at_sale), 0) END DESC,
            o.order_date DESC
        """, nativeQuery = true)
    List<Object[]> findOrders(
            @Param("customer") String customer,
            @Param("search") String search,
            @Param("sortField") String sortField,
            @Param("sortDir") String sortDir
    );

    /**
     * Получает уникальный отсортированный список клиентов-покупателей для выпадающего списка.
     */
    @Query(value = "SELECT DISTINCT name FROM organizations WHERE is_buyer = true ORDER BY name", nativeQuery = true)
    List<String> findAllCustomers();
}