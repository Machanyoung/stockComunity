package stockproject.demo.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockPrice;

public interface StockPriceRepository extends JpaRepository<StockPrice, Long> {

    List<StockPrice> findAllByStockOrderByPriceDateAsc(Stock stock);

    List<StockPrice> findAllByStockAndPriceDateBetweenOrderByPriceDateAsc(Stock stock, LocalDate startDate, LocalDate endDate);

    boolean existsByStock(Stock stock);
}
