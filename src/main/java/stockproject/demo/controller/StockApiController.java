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
import stockproject.demo.web.dto.StockPriceResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stocks")
public class StockApiController {

    private final StockService stockService;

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
        if (start != null && end != null) {
            prices = stockService.getPricesBetween(stock, start, end);
        } else {
            prices = stockService.getPrices(stock);
        }

        List<StockPriceResponse> response = prices.stream()
                .map(StockPriceResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
