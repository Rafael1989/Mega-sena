import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { BetValidationResponse } from '../../models/bet-validation-response.model';

@Component({
  selector: 'app-bet-result',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './bet-result.component.html',
  styleUrl: './bet-result.component.scss',
})
export class BetResultComponent {
  @Input() result!: BetValidationResponse;
}
