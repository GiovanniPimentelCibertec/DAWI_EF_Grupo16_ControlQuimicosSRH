import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Historial } from '../models/modelos';

@Service()
export class HistorialApi {
  private readonly http = inject(HttpClient);

  listar(): Observable<Historial[]> {
    return this.http.get<Historial[]>(`${API_URL}/historial`);
  }
}
