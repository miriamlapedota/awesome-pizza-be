package it.adesso.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import it.adesso.common.OrderStatus;
import it.adesso.dto.OrderDto;
import it.adesso.dto.OrderResponseDto;
import it.adesso.entity.PizzaOrder;
import it.adesso.repository.OrderRepository;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

  @Mock
  private OrderRepository orderRepository;

  private OrderService orderService;

  @BeforeEach
  void init() {
    this.orderService = new OrderService(orderRepository);
  }

  @Test
  void getOrderState() {
    // no order exist
    Long orderId = 15L;
    when(this.orderRepository.findById(Mockito.any())).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> {this.orderService.getOrderState(orderId);});

    // valid order
    PizzaOrder order = PizzaOrder.builder().id(1L).createdAt(OffsetDateTime.now())
        .status(OrderStatus.CREATED.name()).build();

    when(this.orderRepository.findById(Mockito.any())).thenReturn(Optional.of(order));

    assertEquals(OrderStatus.CREATED.getStatus(), this.orderService.getOrderState(1L));
  }

  @Test
  void getNextPizzaFail() {
    // no other orders
    when(this.orderRepository.findFirstByStatusOrderByCreatedAt(Mockito.any()))
        .thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> {
      this.orderService.getNextPizza();
    });

  }

  @Test
  void getNextPizzaPass() {
    // an order in queue
    PizzaOrder order = PizzaOrder.builder().id(1L).status(OrderStatus.CREATED.name()).build();

    OrderResponseDto orderResponseDto = OrderResponseDto.builder().id(1L)
        .status(OrderStatus.IN_PROGRESS.name()).build();

    when(this.orderRepository.findFirstByStatusOrderByCreatedAt(Mockito.any()))
        .thenReturn(Optional.of(order));
    when(this.orderRepository.saveAndFlush(Mockito.any())).thenReturn(order);

    assertEquals(orderResponseDto, this.orderService.getNextPizza());
  }

  @Test
  void createOrderFail() {
    // error in parameters
    OrderDto orderDto = OrderDto.builder().build();
    lenient().when(this.orderRepository.save(Mockito.any())).thenThrow(new IllegalArgumentException());
    assertThrows(ResponseStatusException.class, () -> {this.orderService.createOrder(orderDto);});
  }

  @Test
  void createOrderPass() {
    // order created
    OrderDto orderDto = OrderDto.builder().build();

    PizzaOrder order = PizzaOrder.builder().id(1L).createdAt(OffsetDateTime.now())
        .status(OrderStatus.CREATED.name()).build();

    when(this.orderRepository.save(Mockito.any())).thenReturn(order);
    assertEquals(1L, this.orderService.createOrder(orderDto));
  }
}