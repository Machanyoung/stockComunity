package stockproject.demo.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import stockproject.demo.domain.Stock;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByCode(String code);
}
