package it.adesso.service;

import it.adesso.common.OrderStatus;
import it.adesso.dto.OrderDetailDto;
import it.adesso.dto.OrderDto;
import it.adesso.dto.OrderResponseDto;
import it.adesso.entity.PizzaOrder;
import it.adesso.repository.OrderRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

  private final OrderRepository orderRepository;

  public OrderService(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

  public String getOrderState(Long orderId){
    PizzaOrder order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Order not found"));
    return OrderStatus.valueOf(order.getStatus()).getStatus();
  }

  public OrderResponseDto getCurrentOrder(){
    Optional<PizzaOrder> order = orderRepository.findFirstByStatusOrderByCreatedAt(
        OrderStatus.IN_PROGRESS.name());
    return order.map(OrderService::getOrderResponseDto).orElse(null);
  }

  public OrderResponseDto getNextPizza(){
    PizzaOrder order = orderRepository.findFirstByStatusOrderByCreatedAt(
        OrderStatus.CREATED.name()).orElseThrow(() -> new RuntimeException("No other orders were found"));
    order.setStatus(OrderStatus.IN_PROGRESS.name());
    orderRepository.saveAndFlush(order);
    return getOrderResponseDto(order);
  }

  private static OrderResponseDto getOrderResponseDto(PizzaOrder order) {
    return OrderResponseDto.builder()
        .orderDetails(order.getOrderDetails() != null ? order.getOrderDetails().stream()
            .map(d -> OrderDetailDto.builder()
                .number(d.getNumber()).pizzaName(d.getPizzaName()).build()).toList() : null)
        .id(order.getId())
        .status(order.getStatus())
        .build();
  }

  public void setOrderReady(Long orderId){
    orderRepository.findById(orderId).ifPresent(order -> {
      order.setStatus(OrderStatus.READY.name());
      orderRepository.saveAndFlush(order);
    });
  }

  public List<OrderResponseDto> getAllOrders(){
    return orderRepository.findAll().stream().map(OrderService::getOrderResponseDto).toList();
  }

  public List<OrderResponseDto> getAllInQueueOrders(){
    return orderRepository.findAllByStatus(OrderStatus.CREATED.name())
        .stream().map(OrderService::getOrderResponseDto).toList();
  }

  public Long createOrder(OrderDto orderDto){
    try {
      ModelMapper modelMapper = new ModelMapper();
      PizzaOrder pizzaOrder = modelMapper.map(orderDto, PizzaOrder.class);
      pizzaOrder.setStatus(OrderStatus.CREATED.name());
      pizzaOrder.setCreatedAt(OffsetDateTime.now());
      if (pizzaOrder.getOrderDetails() != null)
          pizzaOrder.getOrderDetails().forEach(i -> i.setPizzaOrder(pizzaOrder));

      return this.orderRepository.save(pizzaOrder).getId();
    } catch (Exception e){
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot create order");
    }
  }








}
