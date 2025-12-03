package stockproject.demo.config;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockPrice;
import stockproject.demo.repository.StockPriceRepository;
import stockproject.demo.repository.StockRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class SampleDataInitializer {

    private static final int PRICE_SAMPLE_DAYS = 30;

    private final StockRepository stockRepository;
    private final StockPriceRepository priceRepository;
    private final JdbcTemplate jdbcTemplate;

    @Value("${stock.seed.query:}")
    private String stockSeedQuery;

    @PostConstruct
    @Transactional
    public void loadSampleData() {
        if (stockRepository.count() > 0) {
            log.info("Sample data already exists. Skipping initialization.");
            return;
        }

        //예외처리
        if (!StringUtils.hasText(stockSeedQuery)) {
            log.warn("stock.seed.query 속성이 설정되지 않아 샘플 데이터 초기화를 건너뜁니다.");
            return;
        }

        List<SeedStockRow> rows;
        try {
            rows = jdbcTemplate.query(stockSeedQuery, (rs, rowNum) ->
                    new SeedStockRow(
                            rs.getString("code"),
                            rs.getString("name"),
                            rs.getString("market"),
                            rs.getString("description")));//디스크립션 추가
        } catch (DataAccessException e) {
            log.error("stock.seed.query 실행 중 오류가 발생하여 샘플 데이터 초기화를 건너뜁니다.", e);
            return;
        }

        if (rows.isEmpty()) {
            log.warn("stock.seed.query 결과가 비어 있어 초기화를 건너뜁니다.");
            return;
        }

        rows.forEach(row -> {
            Stock stock = stockRepository.findByCode(row.code())
                    .map(existing -> {
                        existing.updateDescription(row.description());
                        return existing;
                    })
                    .orElseGet(() -> stockRepository.save(Stock.builder()
                            .code(row.code())
                            .name(row.name())
                            .market(row.market())
                            .description(row.description())
                            .build()));

            if (priceRepository.existsByStock(stock)) {
                return;
            }

            List<StockPrice> prices = generateSamplePrices(stock);
            priceRepository.saveAll(prices);
        });
        log.info("MySQL 데이터 기반으로 기본 종목 데이터와 샘플 가격 정보를 초기화했습니다.");
    }

    private List<StockPrice> generateSamplePrices(Stock stock) {
        List<StockPrice> prices = new ArrayList<>();
        Random random = new Random(stock.getCode().hashCode());
        double basePrice = 50000 + random.nextDouble() * 200000;
        LocalDate today = LocalDate.now();

        for (int i = PRICE_SAMPLE_DAYS; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            double dailyChange = random.nextGaussian() * 1500;
            basePrice = Math.max(1000, basePrice + dailyChange);

            prices.add(StockPrice.builder()
                    .stock(stock)
                    .priceDate(date)
                    .closePrice(Math.round(basePrice * 100.0) / 100.0)
                    .build());
        }
        return prices;
    }

    private record SeedStockRow(String code, String name, String market, String description) {
        private SeedStockRow {
            description = StringUtils.hasText(description)
                    ? description
                    : (name + "에 대한 간단한 설명을 입력해보세요.");
        }
    }
}
