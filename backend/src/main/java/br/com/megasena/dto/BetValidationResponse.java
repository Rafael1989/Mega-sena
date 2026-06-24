package br.com.megasena.dto;

import java.util.List;

public record BetValidationResponse(
        List<Integer> numerosApostados,
        List<Integer> numerosSorteados,
        List<Integer> acertos,
        int quantidadeAcertos,
        boolean premiado,
        String mensagem
) {
}
