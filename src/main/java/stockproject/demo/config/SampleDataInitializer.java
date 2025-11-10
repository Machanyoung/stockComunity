package stockproject.demo.config;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockPrice;
import stockproject.demo.repository.StockPriceRepository;
import stockproject.demo.repository.StockRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class SampleDataInitializer {

    private static final String STOCK_CSV_PATH = "KOSPI_50.csv";
    private static final int PRICE_SAMPLE_DAYS = 60;

    private final StockRepository stockRepository;
    private final StockPriceRepository priceRepository;

    @PostConstruct
    @Transactional
    public void loadSampleData() {
        if (stockRepository.count() > 0) {
            log.info("Sample data already exists. Skipping initialization.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ClassPathResource(STOCK_CSV_PATH).getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                log.warn("CSV 파일에 데이터가 없습니다.");
                return;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.split(",");
                if (tokens.length < 3) {
                    log.warn("잘못된 CSV 라인: {}", line);
                    continue;
                }

                String code = tokens[0].trim();
                String name = tokens[1].trim();
                String market = tokens[2].trim();

                Stock stock = stockRepository.save(Stock.builder()
                        .code(code)
                        .name(name)
                        .market(market)
                        .description(name + "에 대한 간단한 설명을 입력해보세요.")
                        .build());

                List<StockPrice> prices = generateSamplePrices(stock);
                priceRepository.saveAll(prices);
            }
            log.info("기본 종목 데이터와 샘플 가격 정보를 초기화했습니다.");
        } catch (IOException e) {
            log.error("샘플 데이터를 로드하는 중 오류가 발생했습니다.", e);
        }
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
}
