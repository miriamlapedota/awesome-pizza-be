package it.adesso.controller;

import it.adesso.dto.OrderDto;
import it.adesso.dto.OrderResponseDto;
import it.adesso.entity.PizzaOrder;
import it.adesso.service.OrderService;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping(path = "/orders")
public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping("/create")
  public Long create(@RequestBody OrderDto orderDto) {
    return orderService.createOrder(orderDto);
  }

  @GetMapping("/status/{orderId}")
  public String getStateById(@PathVariable Long orderId) {
    return orderService.getOrderState(orderId);
  }

  @GetMapping("/next")
  public OrderResponseDto getNextPizza() {
    return orderService.getNextPizza();
  }

  @GetMapping("/current")
  public OrderResponseDto getCurrentOrder() {
    return orderService.getCurrentOrder();
  }

  @PutMapping("/complete/{orderId}")
  public void update(@PathVariable Long orderId) {
    orderService.setOrderReady(orderId);
  }

  @GetMapping("/list")
  public List<OrderResponseDto> getAll() {
    return orderService.getAllOrders();
  }

  @GetMapping("/queue")
  public List<OrderResponseDto> getQueue() {
    return orderService.getAllInQueueOrders();
  }





}
