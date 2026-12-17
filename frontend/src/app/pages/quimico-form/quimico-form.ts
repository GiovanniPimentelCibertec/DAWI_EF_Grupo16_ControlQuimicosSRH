import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { QuimicoRequest } from '../../models/modelos';
import { QuimicoApi } from '../../services/quimico-api';
import { mensajeDeError } from '../../services/seguridad';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-quimico-form',
  templateUrl: './quimico-form.html',
})
export class QuimicoForm implements OnInit {
  private readonly quimicoApi = inject(QuimicoApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  protected readonly titulo = signal('Nuevo químico');
  protected readonly error = signal('');
  private id: number | null = null;

  protected readonly form = this.fb.nonNullable.group({
    codigo: ['', [Validators.required, Validators.maxLength(10)]],
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    marca: ['', [Validators.required, Validators.maxLength(50)]],
    litrosPorGalon: [null as number | null, [Validators.required, Validators.min(0.01)]],
    kgPorGalon: [null as number | null, [Validators.required, Validators.min(0.01)]],
    stockMinimoKg: [null as number | null, [Validators.required, Validators.min(0)]],
    leadTimeDias: [7 as number | null, [Validators.required, Validators.min(1), Validators.max(90)]],
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.titulo.set('Editar químico');
      this.quimicoApi.obtener(this.id).subscribe(q => this.form.patchValue({
        codigo: q.codigo,
        nombre: q.nombre,
        marca: q.marca,
        litrosPorGalon: q.litrosPorGalon,
        kgPorGalon: q.kgPorGalon,
        stockMinimoKg: q.stockMinimoKg,
        leadTimeDias: q.leadTimeDias,
      }));
    }
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const datos = this.form.getRawValue() as QuimicoRequest;
    const peticion = this.id
      ? this.quimicoApi.actualizar(this.id, datos)
      : this.quimicoApi.crear(datos);

    peticion.subscribe({
      next: () => this.router.navigate(['/quimicos'], { state: { mensaje: 'Químico guardado correctamente' } }),
      error: err => this.error.set(mensajeDeError(err, 'No se pudo guardar el químico')),
    });
  }

  protected invalido(campo: string): boolean {
    const control = this.form.get(campo);
    return !!control && control.invalid && control.touched;
  }
}
