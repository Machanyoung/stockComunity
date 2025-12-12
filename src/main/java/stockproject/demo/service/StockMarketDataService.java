package stockproject.demo.service;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import java.util.List;
import java.util.Collections;
import com.fasterxml.jackson.core.type.TypeReference;


@Slf4j
@Service
@RequiredArgsConstructor
public class StockMarketDataService {

    private final ObjectMapper objectMapper;

    @Value("${stock.python.executable:python3}")
    private String pythonExecutable;
    private Path scriptPath;
    private Path historyScriptPath;


    @jakarta.annotation.PostConstruct
    void preparePythonScript() {
        ClassPathResource resource = new ClassPathResource("scripts/pykrx_quote.py");
        if (!resource.exists()) {
            log.warn("pykrx helper script not found in classpath");
            return;
        }

        try (InputStream inputStream = resource.getInputStream()) {
            Path tempScript = Files.createTempFile("pykrx_quote", ".py");
            Files.copy(inputStream, tempScript, StandardCopyOption.REPLACE_EXISTING);
            this.scriptPath = tempScript;
            log.info("Prepared pykrx helper script at {}", scriptPath.toAbsolutePath());
        } catch (IOException e) {
            log.warn("Failed to copy pykrx helper script", e);
        }

        ClassPathResource historyResource = new ClassPathResource("scripts/pykrx_history.py");
        if (historyResource.exists()) {
            try (InputStream inputStream = historyResource.getInputStream()) {
                Path tempScript = Files.createTempFile("pykrx_history", ".py");
                Files.copy(inputStream, tempScript, StandardCopyOption.REPLACE_EXISTING);
                this.historyScriptPath = tempScript;
                log.info("Prepared pykrx history script at{}", historyScriptPath.toAbsolutePath());
            } catch (IOException e) {
                log.warn("Failed to copy pykrx history script",e);
            }
        }
    }

    public Optional<StockQuote> fetchRealtimeQuote(String code) {
        if (scriptPath == null) {
            log.warn("pykrx script path is not initialized");
            return Optional.empty();
        }

        ProcessBuilder builder = new ProcessBuilder(pythonExecutable, scriptPath.toAbsolutePath().toString(), code);
        builder.redirectErrorStream(true);

        try {
            Process process = builder.start();
            String output;
            try (InputStream inputStream = process.getInputStream()) {
                output = new String(FileCopyUtils.copyToByteArray(inputStream), StandardCharsets.UTF_8);
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.warn("pykrx script exited with code {}. output: {}", exitCode, output);
                return Optional.empty();
            }

            PykrxQuotePayload payload = objectMapper.readValue(output, PykrxQuotePayload.class);
            if (!payload.success() || payload.quote() == null) {
                log.warn("pykrx script returned no data: {}", payload.error());
                return Optional.empty();
            }
            return Optional.of(payload.quote());
        } catch (IOException e) {
            log.warn("Failed to execute pykrx helper script", e);
            return Optional.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("pykrx helper script execution interrupted", e);
            return Optional.empty();
        }
    }

    public List<HistoryPrice> fetchHistoryPrice(String code) {
        if (historyScriptPath == null) {
           return Collections.emptyList();
        }

        ProcessBuilder builder = new ProcessBuilder(pythonExecutable, historyScriptPath.toAbsolutePath().toString(), code);
        builder.redirectErrorStream(true);

        try {
            Process process = builder.start();
            String output;
            try (InputStream inputStream = process.getInputStream()) {
                output = new String(FileCopyUtils.copyToByteArray(inputStream), StandardCharsets.UTF_8);
            }

            //JSON 배열 파싱
            List<HistoryPrice> history = objectMapper.readValue(output, new TypeReference<List<HistoryPrice>>() {});
            return history;

        } catch (Exception e) {
            log.warn("Failed to fetch history price", e);
            return Collections.emptyList();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record PykrxQuotePayload(boolean success, StockQuote quote, String error) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record HistoryPrice(
            @JsonFormat(pattern ="yyyy-MM-dd") LocalDate date,
            double close
    ) {}
    

    public record StockQuote(@JsonFormat(pattern = "yyyy-MM-dd") LocalDate date,
                             double open,
                             double high,
                             double low,
                             double close,
                             long volume,
                             Long marketCap) {
    }
}
