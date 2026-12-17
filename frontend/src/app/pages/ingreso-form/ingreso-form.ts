import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { IngresoRequest, Quimico } from '../../models/modelos';
import { IngresoApi } from '../../services/ingreso-api';
import { QuimicoApi } from '../../services/quimico-api';
import { mensajeDeError } from '../../services/seguridad';

interface Fila {
  quimico: Quimico;
  galones: number | null;
}

@Component({
  imports: [FormsModule, RouterLink, DecimalPipe],
  selector: 'app-ingreso-form',
  templateUrl: './ingreso-form.html',
})
export class IngresoForm implements OnInit {
  private readonly ingresoApi = inject(IngresoApi);
  private readonly quimicoApi = inject(QuimicoApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly titulo = signal('Nuevo ingreso');
  protected readonly error = signal('');
  protected readonly guardando = signal(false);
  protected readonly filas = signal<Fila[]>([]);
  protected numeroGuia = '';
  protected observacion = '';
  private id: number | null = null;

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.quimicoApi.listar().subscribe(quimicos => {
      this.filas.set(quimicos.map(quimico => ({ quimico, galones: null })));
      if (idParam) {
        this.cargar(Number(idParam));
      }
    });
  }

  protected kg(fila: Fila): number {
    return (fila.galones ?? 0) * fila.quimico.kgPorGalon;
  }

  protected totalGalones(): number {
    return this.filas().reduce((suma, fila) => suma + (fila.galones ?? 0), 0);
  }

  protected guardar(): void {
    if (this.guardando()) {
      return;
    }
    this.error.set('');
    if (!this.numeroGuia.trim()) {
      this.error.set('Ingrese el número de guía');
      return;
    }
    if (this.filas().some(fila => fila.galones !== null && (fila.galones < 0 || !Number.isInteger(fila.galones)))) {
      this.error.set('Los galones deben ser números enteros positivos');
      return;
    }
    const detalles = this.filas()
      .filter(fila => (fila.galones ?? 0) > 0)
      .map(fila => ({ idQuimico: fila.quimico.idQuimico, galones: fila.galones as number }));
    if (detalles.length === 0) {
      this.error.set('Ingrese los galones de al menos un químico');
      return;
    }

    const datos: IngresoRequest = {
      numeroGuia: this.numeroGuia.trim(),
      observacion: this.observacion.trim(),
      detalles,
    };
    const peticion = this.id
      ? this.ingresoApi.actualizar(this.id, datos)
      : this.ingresoApi.crear(datos);

    this.guardando.set(true);
    peticion.subscribe({
      next: () => this.router.navigate(['/ingresos'], { state: { mensaje: 'Ingreso guardado y stock actualizado' } }),
      error: err => {
        this.guardando.set(false);
        this.error.set(mensajeDeError(err, 'No se pudo guardar el ingreso'));
      },
    });
  }

  private cargar(id: number): void {
    this.id = id;
    this.titulo.set('Editar ingreso');
    this.ingresoApi.obtener(id).subscribe(ingreso => {
      this.numeroGuia = ingreso.numeroGuia;
      this.observacion = ingreso.observacion ?? '';
      this.filas.update(filas => filas.map(fila => ({
        quimico: fila.quimico,
        galones: ingreso.detalles.find(d => d.idQuimico === fila.quimico.idQuimico)?.galones ?? null,
      })));
    });
  }
}
