package stockproject.demo.web.dto;

import java.time.LocalDate;
import stockproject.demo.domain.StockPrice;

public record StockPriceResponse(LocalDate date, double closePrice) {

    public static StockPriceResponse from(StockPrice price) {
        return new StockPriceResponse(price.getPriceDate(), price.getClosePrice());
    }
}
