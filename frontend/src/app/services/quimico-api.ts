import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Quimico, QuimicoRequest } from '../models/modelos';

@Service()
export class QuimicoApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/quimicos`;

  listar(): Observable<Quimico[]> {
    return this.http.get<Quimico[]>(this.url);
  }

  obtener(id: number): Observable<Quimico> {
    return this.http.get<Quimico>(`${this.url}/${id}`);
  }

  crear(quimico: QuimicoRequest): Observable<Quimico> {
    return this.http.post<Quimico>(this.url, quimico);
  }

  actualizar(id: number, quimico: QuimicoRequest): Observable<Quimico> {
    return this.http.put<Quimico>(`${this.url}/${id}`, quimico);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
