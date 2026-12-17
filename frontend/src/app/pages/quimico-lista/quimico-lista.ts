import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Quimico } from '../../models/modelos';
import { QuimicoApi } from '../../services/quimico-api';
import { mensajeDeError } from '../../services/seguridad';
import { Sesion } from '../../services/sesion';

@Component({
  imports: [RouterLink, DecimalPipe],
  selector: 'app-quimico-lista',
  templateUrl: './quimico-lista.html',
})
export class QuimicoLista implements OnInit {
  private readonly quimicoApi = inject(QuimicoApi);
  protected readonly sesion = inject(Sesion);

  protected readonly quimicos = signal<Quimico[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected readonly porEliminar = signal<Quimico | null>(null);

  ngOnInit(): void {
    this.mensaje.set(history.state?.mensaje ?? '');
    this.listar();
  }

  protected listar(): void {
    this.quimicoApi.listar().subscribe(data => this.quimicos.set(data));
  }

  protected eliminar(): void {
    const quimico = this.porEliminar();
    if (!quimico) {
      return;
    }
    this.porEliminar.set(null);
    this.mensaje.set('');
    this.error.set('');
    this.quimicoApi.eliminar(quimico.idQuimico).subscribe({
      next: () => {
        this.mensaje.set('Químico eliminado');
        this.listar();
      },
      error: err => this.error.set(mensajeDeError(err, 'No se pudo eliminar el químico')),
    });
  }
}
