package krupkoillia.chesstracker.analysisservice;

import krupkoillia.chesstracker.analysisservice.stockfish.StockfishEngine;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import(TestcontainersConfiguration.class)
@SpringBootTest()
class AnalysisServiceApplicationTests {

    @MockitoBean
    private StockfishEngine stockfishEngine;

    @Test
    void contextLoads() {
    }

}
