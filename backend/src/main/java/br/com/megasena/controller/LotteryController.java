package br.com.megasena.controller;

import br.com.megasena.dto.ApiErrorResponse;
import br.com.megasena.dto.BetRequest;
import br.com.megasena.dto.BetValidationResponse;
import br.com.megasena.dto.DrawResponse;
import br.com.megasena.service.LotteryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Loteria", description = "Endpoints da Mega Sena simplificada")
@SecurityRequirement(name = "bearer-jwt")
public class LotteryController {

    private final LotteryService lotteryService;

    public LotteryController(LotteryService lotteryService) {
        this.lotteryService = lotteryService;
    }

    @PostMapping("/sorteios")
    @Operation(summary = "Gera um novo sorteio", description = "Realiza um novo sorteio de 6 numeros entre 1 e 60.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sorteio gerado com sucesso",
            content = @Content(schema = @Schema(implementation = DrawResponse.class))),
        @ApiResponse(responseCode = "401", description = "Nao autenticado")
    })
    public ResponseEntity<DrawResponse> generateDraw() {
        return ResponseEntity.ok(lotteryService.generateDraw());
    }

    @GetMapping("/sorteios/atual")
    @Operation(summary = "Retorna o sorteio atual", description = "Retorna o sorteio vigente ou 204 se ainda nao houver um.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sorteio atual",
            content = @Content(schema = @Schema(implementation = DrawResponse.class))),
        @ApiResponse(responseCode = "204", description = "Nenhum sorteio realizado ainda"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado")
    })
    public ResponseEntity<DrawResponse> getCurrentDraw() {
        return lotteryService.getCurrentDraw()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/apostas/conferir")
    @Operation(summary = "Confere uma aposta", description = "Valida entre 6 e 20 numeros selecionados contra o sorteio atual.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Aposta conferida",
            content = @Content(schema = @Schema(implementation = BetValidationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Aposta invalida",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Nao autenticado")
    })
    public ResponseEntity<BetValidationResponse> validateBet(@Valid @RequestBody BetRequest request) {
        return ResponseEntity.ok(lotteryService.validateBet(request));
    }
}

