package stockproject.demo.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockComment;
import stockproject.demo.service.StockCommentService;
import stockproject.demo.service.StockMarketDataService;
import stockproject.demo.service.StockService;
import stockproject.demo.web.dto.StockCommentRequest;
import stockproject.demo.web.dto.StockPriceResponse;

@Controller
@RequiredArgsConstructor
    public class StockViewController {

    private final StockService stockService;
    private final StockCommentService commentService;
    private final StockMarketDataService marketDataService;

    @ModelAttribute("commentForm")
    public StockCommentRequest commentForm() {
        return new StockCommentRequest();
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Stock> stocks = stockService.findAllStocks();
        model.addAttribute("stocks", stocks);
        return "index";
    }

    @GetMapping("/stocks/{code}")
    public String stockDetail(@PathVariable String code, Model model) {
        Stock stock = stockService.getStockByCode(code);

        //pykrx 데이터 사용 컨트롤러
        List<StockMarketDataService.HistoryPrice> historyPrices = marketDataService.fetchHistoryPrice(code);
        List<StockPriceResponse> prices = historyPrices.stream()
                .map(h-> new StockPriceResponse(h.date(), h.close()))
                .toList();

        //더미 데이터 사용 컨트롤러
        /*List<StockPriceResponse> prices = stockService.getPrices(stock).stream()
                .map(StockPriceResponse::from)
                .toList();*/
        StockMarketDataService.StockQuote quote = marketDataService.fetchRealtimeQuote(code).orElse(null);
        List<StockComment> comments = commentService.findLatestComments(stock);

        model.addAttribute("stock", stock);
        model.addAttribute("prices", prices);
        model.addAttribute("latestPrice", prices.isEmpty() ? null : prices.get(prices.size() - 1));
        model.addAttribute("quote", quote);
        model.addAttribute("comments", comments);
        return "stock-detail";
    }

    @PostMapping("/stocks/{code}/comments")
    public String createComment(@PathVariable String code,
                                @Valid @ModelAttribute("commentForm") StockCommentRequest commentRequest,
                                BindingResult bindingResult,
                                Model model) {
        Stock stock = stockService.getStockByCode(code);
        if (bindingResult.hasErrors()) {
            List<StockComment> comments = commentService.findLatestComments(stock);
            model.addAttribute("stock", stock);
            model.addAttribute("comments", comments);
            return "stock-detail";
        }

        commentService.createComment(stock, commentRequest.getAuthor(), commentRequest.getContent(),
                commentRequest.getPassword());
        return "redirect:/stocks/" + code;
    }

    @PostMapping("/stocks/{code}/comments/{commentId}/delete")
    public String deleteComment(@PathVariable String code,
                                @PathVariable Long commentId,
                                @RequestParam(name = "password", required = false) String password,
                                Model model) {
        Stock stock = stockService.getStockByCode(code);
        if (!StringUtils.hasText(password) || !commentService.deleteComment(stock, commentId, password)) {
            List<StockComment> comments = commentService.findLatestComments(stock);
            model.addAttribute("stock", stock);
            model.addAttribute("comments", comments);
            model.addAttribute("deleteErrorCommentId", commentId);
            model.addAttribute("deleteErrorMessage", "비밀번호가 일치하지 않습니다.");
            return "stock-detail";
        }

        return "redirect:/stocks/" + code;
    }
}
