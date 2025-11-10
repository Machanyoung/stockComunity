package stockproject.demo.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import stockproject.demo.domain.Stock;
import stockproject.demo.domain.StockComment;
import stockproject.demo.service.StockCommentService;
import stockproject.demo.service.StockService;
import stockproject.demo.web.dto.StockCommentRequest;

@Controller
@RequiredArgsConstructor
public class StockViewController {

    private final StockService stockService;
    private final StockCommentService commentService;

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
        List<StockComment> comments = commentService.findLatestComments(stock);

        model.addAttribute("stock", stock);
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

        commentService.createComment(stock, commentRequest.getAuthor(), commentRequest.getContent());
        return "redirect:/stocks/" + code;
    }
}
