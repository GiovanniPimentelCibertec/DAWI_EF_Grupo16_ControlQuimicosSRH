import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Operario, OperarioRequest } from '../models/modelos';

@Service()
export class OperarioApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/operarios`;

  listar(): Observable<Operario[]> {
    return this.http.get<Operario[]>(this.url);
  }

  obtenerPorDni(dni: string): Observable<Operario> {
    return this.http.get<Operario>(`${this.url}/dni/${dni}`);
  }

  crear(operario: OperarioRequest): Observable<Operario> {
    return this.http.post<Operario>(this.url, operario);
  }

  actualizar(id: number, operario: OperarioRequest): Observable<Operario> {
    return this.http.put<Operario>(`${this.url}/${id}`, operario);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
