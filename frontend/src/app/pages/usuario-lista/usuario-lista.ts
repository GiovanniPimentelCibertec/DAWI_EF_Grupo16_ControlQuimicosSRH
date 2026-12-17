import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Rol, Usuario, UsuarioRequest } from '../../models/modelos';
import { mensajeDeError } from '../../services/seguridad';
import { UsuarioApi } from '../../services/usuario-api';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-usuario-lista',
  templateUrl: './usuario-lista.html',
})
export class UsuarioLista implements OnInit {
  private readonly usuarioApi = inject(UsuarioApi);
  private readonly fb = inject(FormBuilder);

  protected readonly usuarios = signal<Usuario[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected readonly idEnEdicion = signal<number | null>(null);
  protected readonly roles: Rol[] = ['SISTEMAS', 'LOGISTICA', 'PLANTA', 'OPERATIVO'];

  protected nombreRol(rol: string): string {
    const nombres: Record<string, string> = {
      SISTEMAS: 'Sistemas',
      LOGISTICA: 'Logística',
      PLANTA: 'Planta',
      OPERATIVO: 'Operativo',
    };
    return nombres[rol] ?? rol;
  }

  protected readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(30)]],
    password: ['', [Validators.maxLength(50)]],
    nombres: ['', [Validators.required, Validators.maxLength(100)]],
    rol: ['LOGISTICA' as Rol, Validators.required],
    activo: [true],
  });

  ngOnInit(): void {
    this.listar();
  }

  protected listar(): void {
    this.usuarioApi.listar().subscribe(data => this.usuarios.set(data));
  }

  protected editar(usuario: Usuario): void {
    this.idEnEdicion.set(usuario.idUsuario);
    this.form.setValue({
      username: usuario.username,
      password: '',
      nombres: usuario.nombres,
      rol: usuario.rol,
      activo: usuario.activo,
    });
    this.form.controls.username.disable();
  }

  protected limpiar(): void {
    this.idEnEdicion.set(null);
    this.form.controls.username.enable();
    this.form.reset({ username: '', password: '', nombres: '', rol: 'LOGISTICA', activo: true });
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.mensaje.set('');
    this.error.set('');
    const datos = this.form.getRawValue() as UsuarioRequest;
    const id = this.idEnEdicion();
    if (!id && datos.password.length < 6) {
      this.error.set('La contraseña debe tener al menos 6 caracteres');
      return;
    }
    const peticion = id
      ? this.usuarioApi.actualizar(id, datos)
      : this.usuarioApi.crear(datos);

    peticion.subscribe({
      next: () => {
        this.mensaje.set('Usuario guardado correctamente');
        this.limpiar();
        this.listar();
      },
      error: err => this.error.set(mensajeDeError(err, 'No se pudo guardar el usuario')),
    });
  }

  protected invalido(campo: string): boolean {
    const control = this.form.get(campo);
    return !!control && control.invalid && control.touched;
  }
}
