import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Operario, OperarioRequest } from '../../models/modelos';
import { OperarioApi } from '../../services/operario-api';
import { mensajeDeError } from '../../services/seguridad';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-operario-lista',
  templateUrl: './operario-lista.html',
})
export class OperarioLista implements OnInit {
  private readonly operarioApi = inject(OperarioApi);
  private readonly fb = inject(FormBuilder);

  protected readonly operarios = signal<Operario[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected readonly porEliminar = signal<Operario | null>(null);
  protected readonly idEnEdicion = signal<number | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
    nombres: ['', [Validators.required, Validators.maxLength(100)]],
    activo: [true],
  });

  ngOnInit(): void {
    this.listar();
  }

  protected listar(): void {
    this.operarioApi.listar().subscribe(data => this.operarios.set(data));
  }

  protected editar(operario: Operario): void {
    this.idEnEdicion.set(operario.idOperario);
    this.form.setValue({ dni: operario.dni, nombres: operario.nombres, activo: operario.activo });
  }

  protected limpiar(): void {
    this.idEnEdicion.set(null);
    this.form.reset({ dni: '', nombres: '', activo: true });
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.mensaje.set('');
    this.error.set('');
    const datos = this.form.getRawValue() as OperarioRequest;
    const id = this.idEnEdicion();
    const peticion = id
      ? this.operarioApi.actualizar(id, datos)
      : this.operarioApi.crear(datos);

    peticion.subscribe({
      next: () => {
        this.mensaje.set('Operario guardado correctamente');
        this.limpiar();
        this.listar();
      },
      error: err => this.error.set(mensajeDeError(err, 'No se pudo guardar el operario')),
    });
  }

  protected eliminar(): void {
    const operario = this.porEliminar();
    if (!operario) {
      return;
    }
    this.porEliminar.set(null);
    this.mensaje.set('');
    this.error.set('');
    this.operarioApi.eliminar(operario.idOperario).subscribe({
      next: () => {
        this.mensaje.set('Operario eliminado');
        this.listar();
      },
      error: err => this.error.set(mensajeDeError(err, 'No se pudo eliminar el operario')),
    });
  }

  protected invalido(campo: string): boolean {
    const control = this.form.get(campo);
    return !!control && control.invalid && control.touched;
  }
}
