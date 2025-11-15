package stockproject.demo.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockComment;
import stockproject.demo.repository.StockCommentRepository;
import stockproject.demo.repository.StockRepository;

@DataJpaTest
class StockCommentServiceTest {

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StockCommentRepository stockCommentRepository;

    private StockCommentService stockCommentService;

    private PasswordEncoder passwordEncoder;

    private Stock stock;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        stockCommentService = new StockCommentService(stockCommentRepository, passwordEncoder);
        stock = stockRepository.save(Stock.builder()
                .code("000001")
                .name("샘플 종목")
                .market("KOSPI")
                .description("설명")
                .build());
    }

    @Test
    @DisplayName("댓글을 작성하면 비밀번호가 해시로 저장되고 생성 시간이 기록된다")
    void createCommentStoresHashedPasswordAndTimestamp() {
        StockComment comment = stockCommentService.createComment(stock, "작성자", "내용", "1234");

        Optional<StockComment> found = stockCommentRepository.findById(comment.getId());
        assertThat(found).isPresent();
        StockComment saved = found.get();

        assertThat(saved.getPasswordHash()).isNotEqualTo("1234");
        assertThat(passwordEncoder.matches("1234", saved.getPasswordHash())).isTrue();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getStock().getId()).isEqualTo(stock.getId());
    }

    @Test
    @DisplayName("비밀번호가 일치해야 댓글을 삭제할 수 있다")
    void deleteCommentRequiresMatchingPassword() {
        StockComment comment = stockCommentService.createComment(stock, "작성자", "내용", "abcd");

        boolean deletedWithWrongPassword = stockCommentService.deleteComment(stock, comment.getId(), "wrong");
        assertThat(deletedWithWrongPassword).isFalse();
        assertThat(stockCommentRepository.existsById(comment.getId())).isTrue();

        boolean deletedWithCorrectPassword = stockCommentService.deleteComment(stock, comment.getId(), "abcd");
        assertThat(deletedWithCorrectPassword).isTrue();
        assertThat(stockCommentRepository.existsById(comment.getId())).isFalse();
    }
}
