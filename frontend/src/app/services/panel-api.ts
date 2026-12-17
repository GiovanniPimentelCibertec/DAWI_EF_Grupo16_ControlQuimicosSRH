import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { PanelQuimico } from '../models/modelos';

@Service()
export class PanelApi {
  private readonly http = inject(HttpClient);

  resumen(): Observable<PanelQuimico[]> {
    return this.http.get<PanelQuimico[]>(`${API_URL}/panel`);
  }
}
