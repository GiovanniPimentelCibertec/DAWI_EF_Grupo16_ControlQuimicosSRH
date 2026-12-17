import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Consumo, Operario, PanelQuimico, Quimico } from '../../models/modelos';
import { CodigoPipe } from '../../pipes/codigo';
import { ConsumoApi } from '../../services/consumo-api';
import { OperarioApi } from '../../services/operario-api';
import { PanelApi } from '../../services/panel-api';
import { QuimicoApi } from '../../services/quimico-api';
import { mensajeDeError } from '../../services/seguridad';

interface Tarjeta {
  quimico: Quimico;
  kg: number | null;
}

@Component({
  imports: [FormsModule, DatePipe, DecimalPipe, CodigoPipe],
  selector: 'app-operativo',
  templateUrl: './operativo.html',
})
export class Operativo implements OnInit, OnDestroy {
  private static readonly SEGUNDOS_SIN_USO = 600;

  private readonly operarioApi = inject(OperarioApi);
  private readonly quimicoApi = inject(QuimicoApi);
  private readonly consumoApi = inject(ConsumoApi);
  private readonly panelApi = inject(PanelApi);

  protected readonly operario = signal<Operario | null>(null);
  protected readonly tarjetas = signal<Tarjeta[]>([]);
  protected readonly seleccion = signal<Tarjeta | null>(null);
  protected readonly historial = signal<Consumo[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected readonly guardando = signal(false);
  protected readonly resumen = signal<PanelQuimico[]>([]);
  protected dni = '';
  protected readonly segundosRestantes = signal(0);
  private reloj: ReturnType<typeof setInterval> | null = null;

  ngOnInit(): void {
    this.cargarQuimicos();
  }

  ngOnDestroy(): void {
    this.detenerReloj();
  }

  protected entrar(): void {
    this.error.set('');
    this.mensaje.set('');
    if (!/^\d{8}$/.test(this.dni)) {
      this.error.set('El DNI debe tener 8 dígitos');
      return;
    }
    this.operarioApi.obtenerPorDni(this.dni).subscribe({
      next: operario => {
        this.operario.set(operario);
        this.cargar();
        this.reiniciarReloj();
      },
      error: err => this.error.set(mensajeDeError(err, 'No se encontró el operario')),
    });
  }

  protected salir(): void {
    this.detenerReloj();
    this.dni = '';
    this.mensaje.set('');
    this.error.set('');
    this.historial.set([]);
    this.seleccion.set(null);
    this.operario.set(null);
  }

  protected elegir(tarjeta: Tarjeta): void {
    this.error.set('');
    this.mensaje.set('');
    tarjeta.kg = null;
    this.seleccion.set(tarjeta);
    this.reiniciarReloj();
  }

  protected volver(): void {
    this.reiniciarReloj();
    this.error.set('');
    this.seleccion.set(null);
  }

  protected foto(quimico: Quimico): string {
    return `quimicos/${quimico.codigo}.jpg`;
  }

  protected sinFoto(evento: Event, quimico: Quimico): void {
    const imagen = evento.target as HTMLImageElement;
    const dibujo = `quimicos/${quimico.codigo}.svg`;
    if (imagen.src.endsWith('.jpg')) {
      imagen.src = dibujo;
    } else if (!imagen.src.endsWith('generico.svg')) {
      imagen.src = 'quimicos/generico.svg';
    }
  }

  protected estado(quimico: Quimico): string {
    return this.resumen().find(r => r.idQuimico === quimico.idQuimico)?.estado ?? 'VERDE';
  }

  protected textoEstado(quimico: Quimico): string {
    const estado = this.estado(quimico);
    if (estado === 'ROJO') {
      return 'Casi no queda';
    }
    return estado === 'AMARILLO' ? 'Queda poco' : 'Hay suficiente';
  }

  protected dias(quimico: Quimico): number | null {
    return this.resumen().find(r => r.idQuimico === quimico.idQuimico)?.diasCobertura ?? null;
  }

  protected descontar(tarjeta: Tarjeta): void {
    if (this.guardando()) {
      return;
    }
    const operario = this.operario();
    this.reiniciarReloj();
    this.error.set('');
    this.mensaje.set('');
    if (!operario) {
      return;
    }
    if (!tarjeta.kg || tarjeta.kg <= 0) {
      this.error.set(`Ingrese los kg usados de ${tarjeta.quimico.nombre}`);
      return;
    }
    if (tarjeta.kg > tarjeta.quimico.stockKg) {
      this.error.set(`Solo hay ${tarjeta.quimico.stockKg.toFixed(1)} kg de ${tarjeta.quimico.nombre}`);
      return;
    }
    this.guardando.set(true);
    this.consumoApi.registrar({ dni: operario.dni, idQuimico: tarjeta.quimico.idQuimico, kg: tarjeta.kg }).subscribe({
      next: consumo => {
        this.guardando.set(false);
        this.mensaje.set(`Se descontaron ${consumo.kg.toFixed(1)} kg de ${consumo.quimico}. Quedan ${consumo.stockKg.toFixed(1)} kg`);
        this.seleccion.set(null);
        this.cargar();
      },
      error: err => {
        this.guardando.set(false);
        this.error.set(mensajeDeError(err, 'No se pudo registrar el consumo'));
      },
    });
  }

  protected turnoActual(): string {
    const hora = new Date().getHours();
    if (hora >= 6 && hora < 14) {
      return 'Mañana';
    }
    return hora >= 14 && hora < 22 ? 'Tarde' : 'Noche';
  }

  protected nombreTurno(turno: string): string {
    return turno === 'MANANA' ? 'Mañana' : turno === 'TARDE' ? 'Tarde' : 'Noche';
  }

  private cargarQuimicos(): void {
    this.quimicoApi.listar().subscribe({
      next: quimicos => this.tarjetas.set(quimicos.map(quimico => ({ quimico, kg: null }))),
      error: err => this.error.set(mensajeDeError(err, 'No se pudo cargar la lista de químicos')),
    });
    this.panelApi.resumen().subscribe({
      next: data => this.resumen.set(data),
      error: () => this.resumen.set([]),
    });
  }

  protected tiempoRestante(): string {
    const total = this.segundosRestantes();
    const minutos = Math.floor(total / 60);
    const segundos = String(total % 60).padStart(2, '0');
    return `${minutos}:${segundos}`;
  }

  private reiniciarReloj(): void {
    this.detenerReloj();
    this.segundosRestantes.set(Operativo.SEGUNDOS_SIN_USO);
    this.reloj = setInterval(() => {
      this.segundosRestantes.update(valor => valor - 1);
      if (this.segundosRestantes() <= 0) {
        const mensaje = this.mensaje();
        this.salir();
        this.mensaje.set(mensaje ? `${mensaje}. Se cerró la sesión del operario por falta de uso` : 'Se cerró la sesión del operario por falta de uso');
      }
    }, 1000);
  }

  private detenerReloj(): void {
    if (this.reloj !== null) {
      clearInterval(this.reloj);
      this.reloj = null;
    }
  }

  private cargar(): void {
    this.cargarQuimicos();
    this.consumoApi.listar(null, this.operario()?.dni).subscribe(data => this.historial.set(data.slice(0, 20)));
  }
}
