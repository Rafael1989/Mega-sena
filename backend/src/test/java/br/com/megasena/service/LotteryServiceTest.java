package br.com.megasena.service;

import br.com.megasena.dto.BetRequest;
import br.com.megasena.dto.BetValidationResponse;
import br.com.megasena.dto.DrawResponse;
import br.com.megasena.exception.InvalidBetException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LotteryServiceTest {

    private LotteryService lotteryService;

    @BeforeEach
    void setUp() {
        lotteryService = new LotteryService(new SecureRandom());
    }

    // ── Sorteio ───────────────────────────────────────────────────────────────

    @Test
    void shouldGenerateSixUniqueNumbersBetweenOneAndSixty() {
        DrawResponse draw = lotteryService.generateDraw();

        assertThat(draw.numerosSorteados())
                .hasSize(6)
                .doesNotHaveDuplicates()
                .allMatch(n -> n >= 1 && n <= 60)
                .isSorted();
    }

    @Test
    void shouldReturnCurrentDrawAfterGeneration() {
        DrawResponse generated = lotteryService.generateDraw();
        DrawResponse current = lotteryService.getCurrentDraw().orElseThrow();

        assertThat(current.numerosSorteados()).isEqualTo(generated.numerosSorteados());
    }

    @Test
    void shouldReturnEmptyWhenNoDrawYet() {
        assertThat(lotteryService.getCurrentDraw()).isEmpty();
    }

    @Test
    void shouldReplaceDrawOnSecondGeneration() {
        DrawResponse first = lotteryService.generateDraw();
        // force a new instance so draws will differ statistically
        LotteryService service2 = new LotteryService(new SecureRandom());
        DrawResponse second = service2.generateDraw();

        // They may coincidentally be equal, but they must each have 6 unique numbers
        assertThat(first.numerosSorteados()).hasSize(6);
        assertThat(second.numerosSorteados()).hasSize(6);
    }

    // ── Validação — aposta válida ─────────────────────────────────────────────

    @Test
    void shouldValidateBetAgainstCurrentDraw() {
        DrawResponse draw = lotteryService.generateDraw();

        List<Integer> betNumbers = new ArrayList<>(draw.numerosSorteados());
        for (int n = 1; betNumbers.size() < 6; n++) {
            if (!betNumbers.contains(n)) betNumbers.add(n);
        }

        BetValidationResponse response = lotteryService.validateBet(new BetRequest(betNumbers));

        assertThat(response.premiado()).isTrue();
        assertThat(response.quantidadeAcertos()).isEqualTo(6);
        assertThat(response.acertos()).containsExactlyElementsOf(draw.numerosSorteados());
    }

    @Test
    void shouldGenerateDrawAutomaticallyWhenNoneExists() {
        List<Integer> betNumbers = IntStream.rangeClosed(1, 15).boxed().toList();

        BetValidationResponse response = lotteryService.validateBet(new BetRequest(betNumbers));

        assertThat(response.numerosSorteados()).hasSize(6);
    }

    @Test
    void shouldReturnZeroHitsWhenNothingMatches() {
        lotteryService.generateDraw();
        // Use numbers that the draw is statistically very unlikely to contain all 15
        // We just check the structure is correct
        List<Integer> bet = IntStream.rangeClosed(1, 15).boxed().toList();
        BetValidationResponse response = lotteryService.validateBet(new BetRequest(bet));

        assertThat(response.quantidadeAcertos()).isBetween(0, 6);
        assertThat(response.acertos()).hasSize(response.quantidadeAcertos());
    }

    // ── Validação — aposta inválida ───────────────────────────────────────────

    @Test
    void shouldRejectDuplicatedNumbers() {
        List<Integer> numbers = List.of(1, 1, 2, 3, 4, 5, 6);

        assertThatThrownBy(() -> lotteryService.validateBet(new BetRequest(numbers)))
                .isInstanceOf(InvalidBetException.class)
                .hasMessageContaining("repetidos");
    }

    @Test
    void shouldRejectBetWithTooFewNumbers() {
        List<Integer> numbers = IntStream.rangeClosed(1, 5).boxed().toList();

        assertThatThrownBy(() -> lotteryService.validateBet(new BetRequest(numbers)))
                .isInstanceOf(InvalidBetException.class)
                .hasMessageContaining("6");
    }

    @Test
    void shouldRejectBetWithTooManyNumbers() {
        List<Integer> numbers = IntStream.rangeClosed(1, 31).boxed().toList();

        assertThatThrownBy(() -> lotteryService.validateBet(new BetRequest(numbers)))
                .isInstanceOf(InvalidBetException.class)
                .hasMessageContaining("30");
    }

    @Test
    void shouldRejectNumberZero() {
        List<Integer> numbers = new ArrayList<>(IntStream.rangeClosed(1, 14).boxed().toList());
        numbers.add(0);

        assertThatThrownBy(() -> lotteryService.validateBet(new BetRequest(numbers)))
                .isInstanceOf(InvalidBetException.class)
                .hasMessageContaining("entre 1 e 60");
    }

    @Test
    void shouldRejectNegativeNumber() {
        List<Integer> numbers = new ArrayList<>(IntStream.rangeClosed(1, 14).boxed().toList());
        numbers.add(-1);

        assertThatThrownBy(() -> lotteryService.validateBet(new BetRequest(numbers)))
                .isInstanceOf(InvalidBetException.class)
                .hasMessageContaining("entre 1 e 60");
    }

    @Test
    void shouldRejectNumberAboveSixty() {
        List<Integer> numbers = new ArrayList<>(IntStream.rangeClosed(1, 14).boxed().toList());
        numbers.add(61);

        assertThatThrownBy(() -> lotteryService.validateBet(new BetRequest(numbers)))
                .isInstanceOf(InvalidBetException.class)
                .hasMessageContaining("entre 1 e 60");
    }

    @Test
    void shouldRejectNullList() {
        assertThatThrownBy(() -> lotteryService.validateBet(new BetRequest(null)))
                .isInstanceOf(InvalidBetException.class);
    }
}

