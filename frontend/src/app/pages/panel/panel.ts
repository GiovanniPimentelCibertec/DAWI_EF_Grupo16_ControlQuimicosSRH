import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Consumo, Ingreso, PanelQuimico } from '../../models/modelos';
import { ConsumoApi } from '../../services/consumo-api';
import { IngresoApi } from '../../services/ingreso-api';
import { PanelApi } from '../../services/panel-api';
import { Sesion } from '../../services/sesion';

@Component({
  imports: [DatePipe, DecimalPipe, RouterLink],
  selector: 'app-panel',
  templateUrl: './panel.html',
})
export class Panel implements OnInit {
  private readonly panelApi = inject(PanelApi);
  private readonly ingresoApi = inject(IngresoApi);
  private readonly consumoApi = inject(ConsumoApi);
  private readonly sesion = inject(Sesion);

  protected readonly veIngresos = this.sesion.tieneRol('SISTEMAS', 'LOGISTICA', 'PLANTA');

  protected readonly quimicos = signal<PanelQuimico[]>([]);
  protected readonly ingresos = signal<Ingreso[]>([]);
  protected readonly consumos = signal<Consumo[]>([]);

  protected readonly vista = signal<'tanques' | 'cobertura' | 'detalle'>('tanques');
  protected readonly plazoPrueba = signal<number | null>(null);

  protected readonly plazoReal = computed(() => {
    const plazos = this.quimicos().map(q => q.leadTimeDias);
    return plazos.length > 0 ? Math.max(...plazos) : 7;
  });

  protected readonly plazo = computed(() => this.plazoPrueba() ?? this.plazoReal());

  protected readonly escalaDias = computed(() => {
    const dias = this.quimicos().map(q => Math.min(q.diasCobertura ?? 0, 90));
    return Math.ceil(Math.max(this.plazo() * 1.5, ...dias) / 5) * 5;
  });

  protected readonly marcasDias = computed(() => {
    const escala = this.escalaDias();
    return [0, escala / 4, escala / 2, (escala * 3) / 4, escala].map(d => Math.round(d));
  });

  ngOnInit(): void {
    this.panelApi.resumen().subscribe(data => this.quimicos.set(data));
    if (this.veIngresos) {
      this.ingresoApi.listar().subscribe(data => this.ingresos.set(data.slice(0, 5)));
    }
    this.consumoApi.listar().subscribe(data => this.consumos.set(data.slice(0, 8)));
  }

  protected textoEstado(estado: string): string {
    if (estado === 'ROJO') {
      return 'Bajo el stock mínimo';
    }
    if (estado === 'AMARILLO') {
      return 'Pedir ahora';
    }
    return 'Stock suficiente';
  }

  protected topeTanque(q: PanelQuimico): number {
    return Math.max(q.stockKg, q.ingresadoKg, q.puntoPedidoKg * 1.3, q.stockMinimoKg * 1.3, 1);
  }

  protected altura(kg: number, q: PanelQuimico): number {
    return Math.min(100, Math.max(0, (kg * 100) / this.topeTanque(q)));
  }

  protected cambiarPlazo(evento: Event): void {
    this.plazoPrueba.set(Number((evento.target as HTMLInputElement).value));
  }

  protected estadoConPlazo(q: PanelQuimico): string {
    if (this.plazoPrueba() === null) {
      return q.estado;
    }
    if (q.stockKg <= q.stockMinimoKg) {
      return 'ROJO';
    }
    return q.stockKg <= q.consumoDiarioKg * this.plazo() ? 'AMARILLO' : 'VERDE';
  }

  protected anchoDias(dias: number): number {
    return Math.min(100, Math.max(0, (dias * 100) / this.escalaDias()));
  }

  protected porcentaje(parte: number, q: PanelQuimico): number {
    return q.consumidoKg > 0 ? Math.round((parte * 100) / q.consumidoKg) : 0;
  }

  protected nombreTurno(turno: string): string {
    return turno === 'MANANA' ? 'Mañana' : turno === 'TARDE' ? 'Tarde' : 'Noche';
  }
}
