import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CodigoPipe } from '../../pipes/codigo';
import { Consumo, Quimico } from '../../models/modelos';
import { ConsumoApi } from '../../services/consumo-api';
import { QuimicoApi } from '../../services/quimico-api';
import { mensajeDeError } from '../../services/seguridad';
import { Sesion } from '../../services/sesion';

@Component({
  imports: [FormsModule, DatePipe, DecimalPipe, CodigoPipe],
  selector: 'app-consumo-lista',
  templateUrl: './consumo-lista.html',
})
export class ConsumoLista implements OnInit {
  private readonly consumoApi = inject(ConsumoApi);
  private readonly quimicoApi = inject(QuimicoApi);
  protected readonly sesion = inject(Sesion);

  protected readonly consumos = signal<Consumo[]>([]);
  protected readonly limite = signal(50);
  protected readonly visibles = computed(() => this.consumos().slice(0, this.limite()));
  protected readonly quimicos = signal<Quimico[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected readonly porEliminar = signal<Consumo | null>(null);
  protected readonly idEnEdicion = signal<number | null>(null);
  protected idQuimico: number | null = null;
  protected kgCorregido: number | null = null;

  ngOnInit(): void {
    this.quimicoApi.listar().subscribe(data => this.quimicos.set(data));
    this.listar();
  }

  protected listar(): void {
    this.consumoApi.listar(this.idQuimico).subscribe(data => this.consumos.set(data));
  }

  protected verMas(): void {
    this.limite.update(valor => valor + 50);
  }

  protected editar(consumo: Consumo): void {
    this.idEnEdicion.set(consumo.idConsumo);
    this.kgCorregido = consumo.kg;
  }

  protected cancelar(): void {
    this.idEnEdicion.set(null);
  }

  protected guardar(consumo: Consumo): void {
    this.mensaje.set('');
    this.error.set('');
    if (!this.kgCorregido || this.kgCorregido <= 0) {
      this.error.set('Los kg deben ser mayores a cero');
      return;
    }
    this.consumoApi.corregir(consumo.idConsumo, this.kgCorregido).subscribe({
      next: () => {
        this.idEnEdicion.set(null);
        this.mensaje.set('Consumo corregido y stock recalculado');
        this.listar();
      },
      error: err => this.error.set(mensajeDeError(err, 'No se pudo corregir el consumo')),
    });
  }

  protected eliminar(): void {
    const consumo = this.porEliminar();
    if (!consumo) {
      return;
    }
    this.porEliminar.set(null);
    this.mensaje.set('');
    this.error.set('');
    this.consumoApi.eliminar(consumo.idConsumo).subscribe({
      next: () => {
        this.mensaje.set('Consumo eliminado y stock recalculado');
        this.listar();
      },
      error: err => this.error.set(mensajeDeError(err, 'No se pudo eliminar el consumo')),
    });
  }

  protected nombreTurno(turno: string): string {
    return turno === 'MANANA' ? 'Mañana' : turno === 'TARDE' ? 'Tarde' : 'Noche';
  }
}
