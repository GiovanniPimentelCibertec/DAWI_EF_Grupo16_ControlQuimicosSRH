import { HttpClient, HttpParams } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Consumo, ConsumoRequest } from '../models/modelos';

@Service()
export class ConsumoApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/consumos`;

  listar(idQuimico?: number | null, dni?: string | null): Observable<Consumo[]> {
    let params = new HttpParams();
    if (idQuimico) {
      params = params.set('idQuimico', idQuimico);
    }
    if (dni) {
      params = params.set('dni', dni);
    }
    return this.http.get<Consumo[]>(this.url, { params });
  }

  registrar(consumo: ConsumoRequest): Observable<Consumo> {
    return this.http.post<Consumo>(this.url, consumo);
  }

  corregir(id: number, kg: number): Observable<Consumo> {
    return this.http.put<Consumo>(`${this.url}/${id}`, { kg });
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
