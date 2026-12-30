package krupkoillia.chesstracker.analysisservice.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "stockfish")
@Validated
public record StockfishProperties(

        @NotBlank
        String path

) {}
