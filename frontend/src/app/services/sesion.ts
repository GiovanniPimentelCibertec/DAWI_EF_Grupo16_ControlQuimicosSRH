import { HttpClient } from '@angular/common/http';
import { Service, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../api.config';
import { Rol, UsuarioSesion } from '../models/modelos';

const CLAVE_USUARIO = 'quimicos.usuario';
const CLAVE_CREDENCIAL = 'quimicos.credencial';

@Service()
export class Sesion {
  private readonly http = inject(HttpClient);

  readonly usuario = signal<UsuarioSesion | null>(this.leerUsuario());

  login(username: string, password: string): Observable<UsuarioSesion> {
    return this.http.post<UsuarioSesion>(`${API_URL}/auth/login`, { username, password }).pipe(
      tap(usuario => {
        sessionStorage.setItem(CLAVE_USUARIO, JSON.stringify(usuario));
        sessionStorage.setItem(CLAVE_CREDENCIAL, this.codificar(`${username}:${password}`));
        this.usuario.set(usuario);
      }),
    );
  }

  private codificar(texto: string): string {
    const bytes = new TextEncoder().encode(texto);
    return btoa(String.fromCharCode(...bytes));
  }

  logout(): void {
    sessionStorage.removeItem(CLAVE_USUARIO);
    sessionStorage.removeItem(CLAVE_CREDENCIAL);
    this.usuario.set(null);
  }

  credencial(): string | null {
    return sessionStorage.getItem(CLAVE_CREDENCIAL);
  }

  tieneRol(...roles: Rol[]): boolean {
    const actual = this.usuario();
    return !!actual && roles.includes(actual.rol);
  }

  private leerUsuario(): UsuarioSesion | null {
    const texto = sessionStorage.getItem(CLAVE_USUARIO);
    return texto ? (JSON.parse(texto) as UsuarioSesion) : null;
  }
}
