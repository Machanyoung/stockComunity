package stockproject.demo.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockPrice;
import stockproject.demo.repository.StockPriceRepository;
import stockproject.demo.repository.StockRepository;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockPriceRepository stockPriceRepository;

    public List<Stock> findAllStocks() {
        return stockRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    public Stock getStockByCode(String code) {
        return stockRepository.findByCode(code).orElseThrow(() -> new IllegalArgumentException("존재하지 않는 종목 코드입니다: " + code));
    }

    public Optional<Stock> findByCode(String code) {
        return stockRepository.findByCode(code);
    }

    public List<StockPrice> getPrices(Stock stock) {
        return stockPriceRepository.findAllByStockOrderByPriceDateAsc(stock);
    }

    public List<StockPrice> getPricesBetween(Stock stock, LocalDate startDate, LocalDate endDate) {
        return stockPriceRepository.findAllByStockAndPriceDateBetweenOrderByPriceDateAsc(stock, startDate, endDate);
    }

    @Transactional
    public Stock save(Stock stock) {
        return stockRepository.save(stock);
    }

    @Transactional
    public void saveAllPrices(List<StockPrice> prices) {
        stockPriceRepository.saveAll(prices);
    }
}
