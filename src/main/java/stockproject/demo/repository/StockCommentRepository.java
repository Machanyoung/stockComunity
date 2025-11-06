package stockproject.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockComment;

public interface StockCommentRepository extends JpaRepository<StockComment, Long> {

    List<StockComment> findAllByStockOrderByCreatedAtDesc(Stock stock);
}
