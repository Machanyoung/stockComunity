package stockproject.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockComment;
import stockproject.demo.repository.StockCommentRepository;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class StockCommentService {

    private final StockCommentRepository commentRepository;

    public List<StockComment> findLatestComments(Stock stock) {
        return commentRepository.findAllByStockOrderByCreatedAtDesc(stock);
    }

    @Transactional
    public StockComment createComment(Stock stock, String author, String content) {
        StockComment comment = StockComment.create(stock, author, content, LocalDateTime.now());
        return commentRepository.save(comment);
    }
}
