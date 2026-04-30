package com.example.session15_ex3.service;

import com.example.session15_ex3.entity.Order;
import com.example.session15_ex3.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;
    public Page<Order> getOrderHistory(Long userId, String status, int page, int size, String sortBy, String sortDir) {
        List<String> allowedSortFields = Arrays.asList("createdAt", "totalAmount");
        if (!allowedSortFields.contains(sortBy)) {
            sortBy = "createdAt";
        }
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        if (page < 1) {
            page = 1;
        }
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        Page<Order> result = fetchFromDb(userId, status, pageable);
        if (page > 1 && page > result.getTotalPages() && result.getTotalPages() > 0) {
            page = result.getTotalPages();
            pageable = PageRequest.of(page - 1, size, sort);
            result = fetchFromDb(userId, status, pageable);
        }

        return result;
    }

    private Page<Order> fetchFromDb(Long userId, String status, Pageable pageable) {
        if (status == null || status.equalsIgnoreCase("ALL")) {
            return orderRepository.findByUserId(userId, pageable);
        }
        return orderRepository.findByUserIdAndStatus(userId, status, pageable);
    }
}