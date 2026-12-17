import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { CodigoPipe } from '../../pipes/codigo';
import { Historial } from '../../models/modelos';
import { HistorialApi } from '../../services/historial-api';
import { mensajeDeError } from '../../services/seguridad';

@Component({
  imports: [DatePipe, CodigoPipe],
  selector: 'app-historial-lista',
  templateUrl: './historial-lista.html',
})
export class HistorialLista implements OnInit {
  private readonly historialApi = inject(HistorialApi);

  protected readonly filas = signal<Historial[]>([]);
  protected readonly modulo = signal<'TODOS' | 'INGRESO' | 'CONSUMO'>('TODOS');
  protected readonly error = signal('');

  protected readonly visibles = computed(() =>
    this.filas().filter(f => this.modulo() === 'TODOS' || f.modulo === this.modulo()));

  ngOnInit(): void {
    this.historialApi.listar().subscribe({
      next: data => this.filas.set(data),
      error: err => this.error.set(mensajeDeError(err, 'No se pudo cargar el historial')),
    });
  }

  protected nombreRol(rol: string): string {
    const nombres: Record<string, string> = {
      SISTEMAS: 'Sistemas',
      LOGISTICA: 'Logística',
      PLANTA: 'Planta',
      OPERATIVO: 'Operativo',
    };
    return nombres[rol] ?? rol;
  }

  protected prefijo(modulo: string): string {
    return modulo === 'INGRESO' ? 'ING' : 'CON';
  }

  protected nombreAccion(accion: string): string {
    return accion === 'EDITO' ? 'Editó' : 'Eliminó';
  }
}
