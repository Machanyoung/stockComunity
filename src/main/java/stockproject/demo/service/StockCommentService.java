package stockproject.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final PasswordEncoder passwordEncoder;

    public List<StockComment> findLatestComments(Stock stock) {
        return commentRepository.findAllByStockOrderByCreatedAtDesc(stock);
    }

    @Transactional
    public StockComment createComment(Stock stock, String author, String content, String rawPassword) {
        String encodedPassword = passwordEncoder.encode(rawPassword);
        StockComment comment = StockComment.create(stock, author, content, encodedPassword, LocalDateTime.now());
        return commentRepository.save(comment);
    }

    @Transactional
    public boolean deleteComment(Stock stock, Long commentId, String rawPassword) {
        return commentRepository.findById(commentId)
                .filter(comment -> comment.getStock().getId().equals(stock.getId()))
                .filter(comment -> passwordEncoder.matches(rawPassword, comment.getPasswordHash()))
                .map(comment -> {
                    commentRepository.delete(comment);
                    return true;
                })
                .orElse(false);
    }
}
