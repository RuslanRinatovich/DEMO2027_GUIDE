package com.orderapp.controller;

import com.orderapp.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Контроллер веб-интерфейса для управления отображением, фильтрацией,
 * поиском и сортировкой заказов.
 */
@Controller
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Главная страница приложения. Принимает параметры фильтрации, поиска и сортировки.
     */
    @GetMapping("/")
    public String index(
            @RequestParam(required = false) String customer,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortDir,
            Model model
    ) {
        // Устанавливаем параметры сортировки по умолчанию при первом открытии
        if (sortField == null || sortField.isEmpty()) sortField = "customer_name";
        if (sortDir == null || sortDir.isEmpty()) sortDir = "asc";

        List<Object[]> rows = Collections.emptyList();
        List<String> customers = Collections.emptyList();

        // Обработка исключений: приложение не завершится аварийно при сбое подключения к БД
        try {
            rows = orderRepository.findOrders(customer, search, sortField, sortDir);
            customers = orderRepository.findAllCustomers();
        } catch (Exception e) {
            System.err.println("Ошибка при обращении к базе данных: " + e.getMessage());
            model.addAttribute("errorMessage",
                    "Не удалось загрузить данные из базы данных. Проверьте подключение к серверу PostgreSQL.");
        }

        // Расчёт статистики по текущей выборке
        int totalOrders = rows.size();
        BigDecimal totalSum = BigDecimal.ZERO;
        for (Object[] row : rows) {
            if (row[6] != null) {
                BigDecimal sum = new BigDecimal(row[6].toString());
                totalSum = totalSum.add(sum);
            }
        }

        // Передаём все данные и текущие состояния элементов управления в шаблон index.html
        model.addAttribute("orders", rows);
        model.addAttribute("customers", customers);
        model.addAttribute("selectedCustomer", customer);
        model.addAttribute("searchText", search);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalSum", totalSum);

        return "index";
    }

    /**
     * Обработка нажатия кнопки «Фильтровать».
     */
    @PostMapping("/filter")
    public String filter(@RequestParam(required = false) String customer) {
        if (customer == null || customer.isEmpty()) {
            return "redirect:/";
        }
        String encoded = URLEncoder.encode(customer, StandardCharsets.UTF_8);
        return "redirect:/?customer=" + encoded;
    }

    /**
     * Обработка нажатия кнопки «Показать все» (сброс фильтров и поиска).
     */
    @PostMapping("/reset")
    public String reset() {
        return "redirect:/";
    }

    /**
     * Обработка нажатия кнопки «Найти».
     */
    @PostMapping("/search")
    public String search(@RequestParam(required = false) String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            return "redirect:/";
        }
        String encoded = URLEncoder.encode(searchText, StandardCharsets.UTF_8);
        return "redirect:/?search=" + encoded;
    }
}