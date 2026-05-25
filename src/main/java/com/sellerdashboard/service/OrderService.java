package com.sellerdashboard.service;

import com.sellerdashboard.exception.ResourceNotFoundException;
import com.sellerdashboard.mapper.DomainEnumConverter;
import com.sellerdashboard.mapper.OrderMapper;
import com.sellerdashboard.model.SalesOrder;
import com.sellerdashboard.model.enums.OrderState;
import com.sellerdashboard.model.enums.OrderStatus;
import com.sellerdashboard.repository.SalesOrderRepository;
import com.sellerdashboard.model.OrderDetailResponse;
import com.sellerdashboard.model.OrderPageResponse;
import com.sellerdashboard.model.OrderSummary;
import com.sellerdashboard.specification.OrderSpecification;
import com.sellerdashboard.util.PageResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final SalesOrderRepository salesOrderRepository;
    private final OrderMapper orderMapper;
    private final DomainEnumConverter enumConverter;

    @Transactional(readOnly = true)
    public OrderPageResponse list(
            Long sellerId,
            List<com.sellerdashboard.model.OrderStatus> statuses,
            List<com.sellerdashboard.model.OrderState> states,
            String incrementId,
            String buyerEmail,
            LocalDateTime createdFrom,
            LocalDateTime createdTo,
            Pageable pageable) {

        List<OrderStatus> domainStatuses = enumConverter.toDomainOrderStatuses(statuses);
        List<OrderState> domainStates = enumConverter.toDomainOrderStates(states);

        Page<SalesOrder> page = salesOrderRepository.findAll(
                OrderSpecification.withFilter(sellerId, domainStatuses, domainStates, incrementId, buyerEmail, createdFrom, createdTo),
                pageable);

        return PageResponses.map(page, orderMapper::toSummary, pageSetter());
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse get(Long sellerId, Long orderId) {
        SalesOrder order = findOwned(sellerId, orderId);
        order.getItems().size();
        return orderMapper.toDetail(order);
    }

    public SalesOrder findOwned(Long sellerId, Long orderId) {
        return salesOrderRepository.findByEntityIdAndSellerId(orderId, sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    private PageResponses.PageSetter<OrderSummary, OrderPageResponse> pageSetter() {
        return new PageResponses.PageSetter<>() {
            @Override
            public OrderPageResponse create() {
                return new OrderPageResponse();
            }

            @Override
            public void setContent(OrderPageResponse target, java.util.List<OrderSummary> content) {
                target.setContent(content);
            }

            @Override
            public void setPage(OrderPageResponse target, int page) {
                target.setPage(page);
            }

            @Override
            public void setSize(OrderPageResponse target, int size) {
                target.setSize(size);
            }

            @Override
            public void setTotalElements(OrderPageResponse target, long totalElements) {
                target.setTotalElements(totalElements);
            }

            @Override
            public void setTotalPages(OrderPageResponse target, int totalPages) {
                target.setTotalPages(totalPages);
            }
        };
    }
}
