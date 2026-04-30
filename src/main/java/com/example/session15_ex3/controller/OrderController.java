package com.example.session15_ex3.controller;

import com.example.session15_ex3.entity.Order;
import com.example.session15_ex3.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String viewOrderHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Model model) {

        Long currentUserId = 1L;

        Page<Order> orderPage = orderService.getOrderHistory(currentUserId, status, page, size, sortBy, sortDir);

        model.addAttribute("orderPage", orderPage);
        model.addAttribute("currentPage", orderPage.getNumber() + 1);
        model.addAttribute("currentStatus", status);
        model.addAttribute("currentSortBy", sortBy);
        model.addAttribute("currentSortDir", sortDir);

        return "order-history";
    }
}