import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-number-selector',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './number-selector.component.html',
  styleUrl: './number-selector.component.scss',
})
export class NumberSelectorComponent {
  @Input() maxSelection = 30;
  @Input() selectedNumbers: Set<number> = new Set<number>();
  @Input() disabled = false;

  @Output() selectionChange = new EventEmitter<Set<number>>();

  readonly numbers = Array.from({ length: 60 }, (_, i) => i + 1);

  isSelected(number: number): boolean {
    return this.selectedNumbers.has(number);
  }

  isDisabled(number: number): boolean {
    return this.disabled || (!this.isSelected(number) && this.selectedNumbers.size >= this.maxSelection);
  }

  toggle(number: number): void {
    if (this.disabled) return;

    const next = new Set(this.selectedNumbers);

    if (next.has(number)) {
      next.delete(number);
    } else if (next.size < this.maxSelection) {
      next.add(number);
    }

    this.selectionChange.emit(next);
  }
}
