package br.com.megasena.dto;

import java.time.Instant;
import java.util.List;

public record DrawResponse(
        List<Integer> numerosSorteados,
        Instant geradoEm
) {
}
