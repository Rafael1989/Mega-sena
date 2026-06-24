package br.com.megasena.service;

import br.com.megasena.dto.BetRequest;
import br.com.megasena.dto.BetValidationResponse;
import br.com.megasena.dto.DrawResponse;
import br.com.megasena.exception.InvalidBetException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class LotteryService {

    private static final Logger log = LoggerFactory.getLogger(LotteryService.class);

    private static final int MIN_NUMBER   = 1;
    private static final int MAX_NUMBER   = 60;
    private static final int MIN_BET_SIZE  = 6;
    private static final int MAX_BET_SIZE  = 30;
    private static final int DRAW_SIZE     = 6;

    private final SecureRandom secureRandom;
    private final AtomicReference<DrawResponse> currentDraw = new AtomicReference<>();

    public LotteryService(SecureRandom secureRandom) {
        this.secureRandom = secureRandom;
    }

    public synchronized DrawResponse generateDraw() {
        List<Integer> availableNumbers = new ArrayList<>(MAX_NUMBER);
        for (int number = MIN_NUMBER; number <= MAX_NUMBER; number++) {
            availableNumbers.add(number);
        }

        Collections.shuffle(availableNumbers, secureRandom);
        List<Integer> drawNumbers = availableNumbers.stream()
                .limit(DRAW_SIZE)
                .sorted()
                .toList();

        DrawResponse draw = new DrawResponse(drawNumbers, Instant.now());
        currentDraw.set(draw);
        log.info("Novo sorteio gerado: {}", drawNumbers);
        return draw;
    }

    public synchronized Optional<DrawResponse> getCurrentDraw() {
        return Optional.ofNullable(currentDraw.get());
    }

    public synchronized BetValidationResponse validateBet(BetRequest request) {
        List<Integer> betNumbers = normalizeAndValidateBet(request.numeros());
        DrawResponse draw = getCurrentDraw().orElseGet(this::generateDraw);

        Set<Integer> drawNumberSet = new HashSet<>(draw.numerosSorteados());
        List<Integer> hits = betNumbers.stream()
                .filter(drawNumberSet::contains)
                .sorted()
                .toList();

        boolean winner = hits.size() == DRAW_SIZE;
        String message = winner
                ? "Parabens! A aposta acertou os 6 numeros sorteados."
                : "A aposta nao foi premiada. Voce acertou " + hits.size() + " de " + DRAW_SIZE + " numero(s).";

        log.debug("Validacao da aposta — acertos: {}/{}, premiada: {}", hits.size(), DRAW_SIZE, winner);

        return new BetValidationResponse(
                betNumbers,
                draw.numerosSorteados(),
                hits,
                hits.size(),
                winner,
                message
        );
    }

    private List<Integer> normalizeAndValidateBet(List<Integer> numbers) {
        if (numbers == null || numbers.size() < MIN_BET_SIZE || numbers.size() > MAX_BET_SIZE) {
            throw new InvalidBetException(
                    "A aposta deve conter entre " + MIN_BET_SIZE + " e " + MAX_BET_SIZE + " numeros.");
        }

        Set<Integer> uniqueNumbers = new HashSet<>(numbers);
        if (uniqueNumbers.size() != numbers.size()) {
            throw new InvalidBetException("A aposta nao pode conter numeros repetidos.");
        }

        boolean hasInvalidNumber = numbers.stream()
                .anyMatch(number -> number == null || number < MIN_NUMBER || number > MAX_NUMBER);
        if (hasInvalidNumber) {
            throw new InvalidBetException("Todos os numeros devem estar entre 1 e 60.");
        }

        return numbers.stream()
                .sorted()
                .toList();
    }
}

