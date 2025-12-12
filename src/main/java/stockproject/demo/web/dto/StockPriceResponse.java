package stockproject.demo.web.dto;

import java.time.LocalDate;

public record StockPriceResponse(LocalDate date, double closePrice) {
}
