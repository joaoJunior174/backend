package com.sellerdashboard.controller;

import com.sellerdashboard.rest.api.OrdersApi;
import com.sellerdashboard.model.OrderDetailResponse;
import com.sellerdashboard.model.OrderPageResponse;
import com.sellerdashboard.model.OrderState;
import com.sellerdashboard.model.OrderStatus;
import com.sellerdashboard.security.SecurityUtils;
import com.sellerdashboard.service.OrderService;
import com.sellerdashboard.util.PageableUtils;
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
            LocalDateTime createdFrom,
            LocalDateTime createdTo) {
        return ResponseEntity.ok(orderService.list(
                SecurityUtils.currentSellerId(),
                status,
                state,
                incrementId,
                buyerEmail,
                createdFrom,
                createdTo,
                PageableUtils.of(page, size, sort)));
    }

    @Override
    public ResponseEntity<OrderDetailResponse> getOrder(Long orderId) {
        return ResponseEntity.ok(orderService.get(SecurityUtils.currentSellerId(), orderId));
    }
}
