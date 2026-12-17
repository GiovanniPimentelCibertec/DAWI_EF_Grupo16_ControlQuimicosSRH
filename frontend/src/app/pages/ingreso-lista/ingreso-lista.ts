import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CodigoPipe } from '../../pipes/codigo';
import { Ingreso } from '../../models/modelos';
import { IngresoApi } from '../../services/ingreso-api';
import { mensajeDeError } from '../../services/seguridad';
import { Sesion } from '../../services/sesion';

@Component({
  imports: [RouterLink, DatePipe, DecimalPipe, CodigoPipe],
  selector: 'app-ingreso-lista',
  templateUrl: './ingreso-lista.html',
})
export class IngresoLista implements OnInit {
  private readonly ingresoApi = inject(IngresoApi);
  protected readonly sesion = inject(Sesion);

  protected readonly ingresos = signal<Ingreso[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected readonly porEliminar = signal<Ingreso | null>(null);

  protected readonly productos = computed(() => {
    const mapa = new Map<number, { idQuimico: number; nombre: string; galones: number }>();
    for (const ingreso of this.ingresos()) {
      for (const d of ingreso.detalles) {
        const fila = mapa.get(d.idQuimico) ?? { idQuimico: d.idQuimico, nombre: d.quimico, galones: 0 };
        fila.galones += d.galones;
        mapa.set(d.idQuimico, fila);
      }
    }
    return [...mapa.values()].sort((a, b) => a.nombre.localeCompare(b.nombre));
  });

  protected detalleDe(ingreso: Ingreso, idQuimico: number) {
    return ingreso.detalles.find(d => d.idQuimico === idQuimico);
  }

  ngOnInit(): void {
    this.mensaje.set(history.state?.mensaje ?? '');
    this.listar();
  }

  protected listar(): void {
    this.ingresoApi.listar().subscribe(data => this.ingresos.set(data));
  }

  protected eliminar(): void {
    const ingreso = this.porEliminar();
    if (!ingreso) {
      return;
    }
    this.porEliminar.set(null);
    this.mensaje.set('');
    this.error.set('');
    this.ingresoApi.eliminar(ingreso.idIngreso).subscribe({
      next: () => {
        this.mensaje.set('Ingreso eliminado y stock recalculado');
        this.listar();
      },
      error: err => this.error.set(mensajeDeError(err, 'No se pudo eliminar el ingreso')),
    });
  }
}
