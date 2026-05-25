package com.hackerrank.challenge.service;

import com.hackerrank.challenge.exception.ResourceNotFoundException;
import com.hackerrank.challenge.mapper.DomainEnumConverter;
import com.hackerrank.challenge.mapper.OrderMapper;
import com.hackerrank.challenge.model.SalesOrder;
import com.hackerrank.challenge.model.enums.OrderState;
import com.hackerrank.challenge.model.enums.OrderStatus;
import com.hackerrank.challenge.repository.SalesOrderRepository;
import com.hackerrank.challenge.model.OrderDetailResponse;
import com.hackerrank.challenge.model.OrderPageResponse;
import com.hackerrank.challenge.model.OrderSummary;
import com.hackerrank.challenge.specification.OrderSpecification;
import com.hackerrank.challenge.util.PageResponses;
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
            List<com.hackerrank.challenge.model.OrderStatus> statuses,
            List<com.hackerrank.challenge.model.OrderState> states,
            String incrementId,
            String buyerEmail,
            String buyer,
            LocalDateTime createdFrom,
            LocalDateTime createdTo,
            Pageable pageable) {

        List<OrderStatus> domainStatuses = enumConverter.toDomainOrderStatuses(statuses);
        List<OrderState> domainStates = enumConverter.toDomainOrderStates(states);

        Page<SalesOrder> page = salesOrderRepository.findAll(
                OrderSpecification.withFilter(
                        sellerId, domainStatuses, domainStates, incrementId, buyerEmail, buyer, createdFrom, createdTo),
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
