package com.hackerrank.challenge.mapper;

import com.hackerrank.challenge.model.SalesOrder;
import com.hackerrank.challenge.model.SalesOrderItem;
import com.hackerrank.challenge.model.Buyer;
import com.hackerrank.challenge.model.OrderDetailResponse;
import com.hackerrank.challenge.model.OrderItem;
import com.hackerrank.challenge.model.OrderSummary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", uses = DomainEnumConverter.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

    @Mapping(target = "id", source = "entityId")
    @Mapping(target = "totalAmount", source = "grandTotal")
    @Mapping(target = "buyer", expression = "java(toBuyer(order))")
    @Mapping(target = "state", source = "state")
    @Mapping(target = "status", source = "status")
    OrderSummary toSummary(SalesOrder order);

    @Mapping(target = "id", source = "entityId")
    @Mapping(target = "totalAmount", source = "grandTotal")
    @Mapping(target = "buyer", expression = "java(toBuyer(order))")
    @Mapping(target = "items", source = "items")
    OrderDetailResponse toDetail(SalesOrder order);

    @Mapping(target = "productName", source = "name")
    @Mapping(target = "quantity", source = "qtyOrdered")
    @Mapping(target = "unitPrice", source = "price")
    OrderItem toItem(SalesOrderItem item);

    List<OrderItem> toItems(List<SalesOrderItem> items);

    default Buyer toBuyer(SalesOrder order) {
        Buyer buyer = new Buyer();
        String name = order.getCustomerFirstname();
        if (order.getCustomerLastname() != null && !order.getCustomerLastname().isBlank()) {
            name = name + " " + order.getCustomerLastname();
        }
        buyer.setName(name);
        buyer.setEmail(order.getCustomerEmail());
        return buyer;
    }
}
