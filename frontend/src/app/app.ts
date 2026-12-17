import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Sesion } from './services/sesion';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  templateUrl: './app.html',
})
export class App {
  protected readonly sesion = inject(Sesion);
  private readonly router = inject(Router);

  protected nombreRol(rol: string): string {
    const nombres: Record<string, string> = {
      SISTEMAS: 'Sistemas',
      LOGISTICA: 'Logística',
      PLANTA: 'Planta',
      OPERATIVO: 'Operativo',
    };
    return nombres[rol] ?? rol;
  }

  protected salir(): void {
    this.sesion.logout();
    this.router.navigate(['/login']);
  }
}
