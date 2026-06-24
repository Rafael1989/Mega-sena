package br.com.megasena.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BetRequest(
        @NotNull(message = "A aposta deve informar os numeros.")
        @Size(min = 6, max = 30, message = "A aposta deve conter entre 6 e 30 numeros.")
        List<@NotNull @Min(value = 1, message = "Numeros devem ser maiores ou iguais a 1.")
             @Max(value = 60, message = "Numeros devem ser menores ou iguais a 60.") Integer> numeros
) {
}
