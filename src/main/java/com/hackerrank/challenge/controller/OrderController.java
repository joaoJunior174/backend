package com.hackerrank.challenge.controller;

import com.hackerrank.challenge.rest.api.OrdersApi;
import com.hackerrank.challenge.model.OrderDetailResponse;
import com.hackerrank.challenge.model.OrderPageResponse;
import com.hackerrank.challenge.model.OrderState;
import com.hackerrank.challenge.model.OrderStatus;
import com.hackerrank.challenge.security.SecurityUtils;
import com.hackerrank.challenge.service.OrderService;
import com.hackerrank.challenge.util.PageableUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("${base.path}")
public class OrderController implements OrdersApi {

    private final OrderService orderService;

    @Override
    public ResponseEntity<OrderPageResponse> listOrders(
            Integer page,
            Integer size,
            List<String> sort,
            List<OrderStatus> status,
            List<OrderState> state,
            String incrementId,
            String buyerEmail,
            String buyer,
            LocalDateTime createdFrom,
            LocalDateTime createdTo) {
        return ResponseEntity.ok(orderService.list(
                SecurityUtils.currentSellerId(),
                status,
                state,
                incrementId,
                buyerEmail,
                buyer,
                createdFrom,
                createdTo,
                PageableUtils.of(page, size, sort)));
    }

    @Override
    public ResponseEntity<OrderDetailResponse> getOrder(Long orderId) {
        return ResponseEntity.ok(orderService.get(SecurityUtils.currentSellerId(), orderId));
    }
}
