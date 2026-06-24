import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { BetRequest } from '../models/bet-request.model';
import { BetValidationResponse } from '../models/bet-validation-response.model';
import { DrawResponse } from '../models/draw-response.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class LotteryApiService {
  private readonly apiUrl = environment.apiUrl;

  constructor(private readonly httpClient: HttpClient) {}

  generateDraw(): Observable<DrawResponse> {
    return this.httpClient
      .post<DrawResponse>(`${this.apiUrl}/sorteios`, {})
      .pipe(catchError(this.handleError));
  }

  validateBet(request: BetRequest): Observable<BetValidationResponse> {
    return this.httpClient
      .post<BetValidationResponse>(`${this.apiUrl}/apostas/conferir`, request)
      .pipe(catchError(this.handleError));
  }

  private handleError(error: HttpErrorResponse): Observable<never> {
    if (error.status === 400 && error.error?.details?.length) {
      return throwError(() => new Error(error.error.details.join(' ')));
    }
    if (error.status === 401) {
      return throwError(() => new Error('Sessão expirada. Faça login novamente.'));
    }
    return throwError(() => new Error('Não foi possível conectar à API. Tente novamente.'));
  }
}

