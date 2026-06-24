import { CommonModule } from '@angular/common';
import { Component, computed, signal } from '@angular/core';
import { BetResultComponent } from '../bet-result/bet-result.component';
import { NumberSelectorComponent } from '../number-selector/number-selector.component';
import { BetValidationResponse } from '../../models/bet-validation-response.model';
import { LotteryApiService } from '../../services/lottery-api.service';

@Component({
  selector: 'app-lottery',
  standalone: true,
  imports: [CommonModule, NumberSelectorComponent, BetResultComponent],
  templateUrl: './lottery.component.html',
  styleUrl: './lottery.component.scss',
})
export class LotteryComponent {
  readonly MAX_SELECTION = 30;

  readonly selectedNumbers = signal<Set<number>>(new Set<number>());
  readonly result = signal<BetValidationResponse | null>(null);
  readonly errorMessage = signal<string | null>(null);
  readonly isSubmitting = signal(false);

  readonly selectedCount = computed(() => this.selectedNumbers().size);
  readonly isSelectionComplete = computed(() => this.selectedCount() === this.MAX_SELECTION);
  readonly selectionMessage = computed(() => {
    const count = this.selectedCount();
    if (count === this.MAX_SELECTION) return 'Aposta pronta para conferência!';
    return `Selecione mais ${this.MAX_SELECTION - count} número(s).`;
  });

  constructor(private readonly lotteryApi: LotteryApiService) {}

  onSelectionChange(next: Set<number>): void {
    this.selectedNumbers.set(next);
    this.result.set(null);
    this.errorMessage.set(null);
  }

  selectRandom(): void {
    const shuffled = Array.from({ length: 60 }, (_, i) => i + 1);
    for (let i = shuffled.length - 1; i > 0; i--) {
      const j = this.unbiasedRandom(i + 1);
      [shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]];
    }
    const picked = new Set(shuffled.slice(0, this.MAX_SELECTION));
    this.selectedNumbers.set(picked);
    this.result.set(null);
    this.errorMessage.set(null);
  }

  clearSelection(): void {
    this.selectedNumbers.set(new Set());
    this.result.set(null);
    this.errorMessage.set(null);
  }

  submitBet(): void {
    if (!this.isSelectionComplete()) {
      this.errorMessage.set(`Selecione exatamente ${this.MAX_SELECTION} números.`);
      return;
    }

    const numeros = Array.from(this.selectedNumbers()).sort((a, b) => a - b);
    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.lotteryApi.validateBet({ numeros }).subscribe({
      next: (response) => {
        this.result.set(response);
        this.isSubmitting.set(false);
      },
      error: (err: Error) => {
        this.errorMessage.set(err.message);
        this.isSubmitting.set(false);
      },
    });
  }

  /** Geração sem viés de módulo usando rejection sampling */
  private unbiasedRandom(max: number): number {
    const limit = 2 ** 32 - (2 ** 32 % max);
    let value: number;
    do {
      const buf = new Uint32Array(1);
      crypto.getRandomValues(buf);
      value = buf[0];
    } while (value >= limit);
    return value % max;
  }
}
