import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'codigo' })
export class CodigoPipe implements PipeTransform {
  transform(id: number, prefijo: string): string {
    return `${prefijo}-${String(id).padStart(6, '0')}`;
  }
}
