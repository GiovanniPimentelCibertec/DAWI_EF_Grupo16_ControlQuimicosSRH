import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { mensajeDeError } from '../../services/seguridad';
import { Sesion } from '../../services/sesion';
import { USUARIOS_PRUEBA, UsuarioPrueba } from './usuarios-prueba';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  templateUrl: './login.html',
})
export class Login {
  private readonly sesion = inject(Sesion);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  protected readonly error = signal('');
  protected readonly cargando = signal(false);
  protected readonly usuariosPrueba = USUARIOS_PRUEBA;

  protected readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.maxLength(30)]],
    password: ['', [Validators.required, Validators.maxLength(50)]],
  });

  protected ingresar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { username, password } = this.form.getRawValue();
    this.error.set('');
    this.cargando.set(true);
    this.sesion.login(username.trim(), password).subscribe({
      next: usuario => this.router.navigate([usuario.rol === 'OPERATIVO' ? '/operativo' : '/panel']),
      error: err => {
        this.cargando.set(false);
        this.error.set(mensajeDeError(err, 'No se pudo iniciar sesión'));
      },
    });
  }

  protected entrarComo(usuario: UsuarioPrueba): void {
    this.form.setValue({ username: usuario.username, password: usuario.password });
    this.ingresar();
  }

  protected invalido(campo: string): boolean {
    const control = this.form.get(campo);
    return !!control && control.invalid && control.touched;
  }
}
