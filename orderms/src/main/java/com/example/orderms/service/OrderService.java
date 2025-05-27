package com.example.orderms.service;

import java.math.BigDecimal;
import java.util.List;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.query.Criteria;
import com.example.orderms.controller.dto.OrderResponse;
import com.example.orderms.entity.OrderEntity;
import com.example.orderms.entity.OrderItem;
import com.example.orderms.listener.OrderCreatedListener;
import com.example.orderms.listener.dto.OrderCreatedEvent;
import com.example.orderms.repository.OrderRepository;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MongoTemplate mongoTemplate;
    private final Logger logger = LoggerFactory.getLogger(OrderService.class);

    public OrderService(OrderRepository orderRepository,
                        MongoTemplate mongoTemplate) {
        this.orderRepository = orderRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public void save(OrderCreatedEvent event) {

        var entity = new OrderEntity();

        entity.setOrderId(event.codigoPedido());
        entity.setCustomerId(event.codigoCliente());
        entity.setItem(getOrderItems(event));
        entity.setTotal(getTotal(event));

        try {
            orderRepository.save(entity);
            logger.info("OrderEntity salvo: {}", entity);
        } catch (Exception e) {
            logger.error("Erro ao salvar OrderEntity: {}", e.getMessage());
        }

    }

    public Page<OrderResponse> findAllByCustomerId(Long customerId, PageRequest pageRequest) {
        var orders = orderRepository.findAllByCustomerId(customerId, pageRequest);

        return orders.map(OrderResponse::fromEntity);
    }

    public BigDecimal findTotalOnOrdersByCustomerId(Long customerId) {
        var aggregations = newAggregation(
                match(Criteria.where("customerId").is(customerId)),
                group().sum("total").as("total")
        );

        var response = mongoTemplate.aggregate(aggregations, "tb_orders", Document.class);

        var result = response.getUniqueMappedResult();
        if (result == null || result.get("total") == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(result.get("total").toString());
    }

    private BigDecimal getTotal(OrderCreatedEvent event) {
        return event.itens()
                .stream()
                .map(i -> {
                    if (i.preco() == null) {
                        logger.warn("Preço para o produto {} é nulo, usando 0.00.", i.produto());
                        return BigDecimal.ZERO; 
                    }
                    return i.preco().multiply(BigDecimal.valueOf(i.quantidade()));
                })
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    private static List<OrderItem> getOrderItems(OrderCreatedEvent event) {
        return event.itens().stream()
                .map(i -> new OrderItem(i.produto(), i.quantidade(), i.preco() != null ? i.preco() : BigDecimal.ZERO))
                .toList();
    }
}