package stockproject.demo.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockPrice;
import stockproject.demo.service.StockService;
import stockproject.demo.service.StockMarketDataService;
import stockproject.demo.web.dto.StockPriceResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stocks")
public class StockApiController {

    private final StockService stockService;
    private final StockMarketDataService marketDataService;

    @GetMapping("/{code}/prices")
    public ResponseEntity<List<StockPriceResponse>> getStockPrices(@PathVariable String code,
                                                                   @RequestParam(required = false)
                                                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                                   LocalDate start,
                                                                   @RequestParam(required = false)
                                                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                                   LocalDate end) {
        Stock stock = stockService.getStockByCode(code);

        List<StockPrice> prices;
        //파이썬 스크립트로 실제 history 가져오기
        List<StockMarketDataService.HistoryPrice> historyPrices = marketDataService.fetchHistoryPrice(code);

        List<StockPriceResponse> response = historyPrices.stream()
                .filter(price -> {
                    if(start != null && price.date().isBefore(start)) return false;
                    if(end != null && price.date().isAfter(end)) return false;
                    return true;
                })
                .map(price -> new StockPriceResponse(price.date(), price.close()))
                .collect(Collectors.toList());


        return ResponseEntity.ok(response);
    }

    @GetMapping("/{code}/quote")
    public ResponseEntity<?> getRealtimeQuote(@PathVariable String code) {
        stockService.getStockByCode(code);
        return marketDataService.fetchRealtimeQuote(code)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(503)
                        .body("실시간 시세를 불러올 수 없습니다. Python/pykrx 환경을 확인해주세요."));
    }
}
