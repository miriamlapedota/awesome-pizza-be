package it.adesso.repository;

import it.adesso.entity.PizzaOrder;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<PizzaOrder, Long> {

  Optional<PizzaOrder> findFirstByStatusOrderByCreatedAt(String orderStatus);

  List<PizzaOrder> findAllByStatus(String orderStatus);
}
