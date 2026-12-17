import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Ingreso, IngresoRequest } from '../models/modelos';

@Service()
export class IngresoApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/ingresos`;

  listar(): Observable<Ingreso[]> {
    return this.http.get<Ingreso[]>(this.url);
  }

  obtener(id: number): Observable<Ingreso> {
    return this.http.get<Ingreso>(`${this.url}/${id}`);
  }

  crear(ingreso: IngresoRequest): Observable<Ingreso> {
    return this.http.post<Ingreso>(this.url, ingreso);
  }

  actualizar(id: number, ingreso: IngresoRequest): Observable<Ingreso> {
    return this.http.put<Ingreso>(`${this.url}/${id}`, ingreso);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
