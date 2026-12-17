import { Routes } from '@angular/router';
import { ConsumoLista } from './pages/consumo-lista/consumo-lista';
import { HistorialLista } from './pages/historial-lista/historial-lista';
import { IngresoForm } from './pages/ingreso-form/ingreso-form';
import { IngresoLista } from './pages/ingreso-lista/ingreso-lista';
import { Login } from './pages/login/login';
import { OperarioLista } from './pages/operario-lista/operario-lista';
import { Operativo } from './pages/operativo/operativo';
import { Panel } from './pages/panel/panel';
import { QuimicoForm } from './pages/quimico-form/quimico-form';
import { QuimicoLista } from './pages/quimico-lista/quimico-lista';
import { UsuarioLista } from './pages/usuario-lista/usuario-lista';
import { conRol, conSesion } from './services/seguridad';

export const routes: Routes = [
  { path: '', redirectTo: 'panel', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'panel', component: Panel, canActivate: [conSesion] },
  { path: 'operativo', component: Operativo, canActivate: [conSesion] },
  { path: 'ingresos', component: IngresoLista, canActivate: [conRol('SISTEMAS', 'LOGISTICA', 'PLANTA')] },
  { path: 'ingresos/nuevo', component: IngresoForm, canActivate: [conRol('SISTEMAS', 'LOGISTICA')] },
  { path: 'ingresos/editar/:id', component: IngresoForm, canActivate: [conRol('SISTEMAS', 'LOGISTICA')] },
  { path: 'consumos', component: ConsumoLista, canActivate: [conSesion] },
  { path: 'quimicos', component: QuimicoLista, canActivate: [conRol('SISTEMAS', 'LOGISTICA', 'PLANTA')] },
  { path: 'quimicos/nuevo', component: QuimicoForm, canActivate: [conRol('SISTEMAS')] },
  { path: 'quimicos/editar/:id', component: QuimicoForm, canActivate: [conRol('SISTEMAS')] },
  { path: 'historial', component: HistorialLista, canActivate: [conRol('SISTEMAS', 'LOGISTICA', 'PLANTA')] },
  { path: 'operarios', component: OperarioLista, canActivate: [conRol('SISTEMAS')] },
  { path: 'usuarios', component: UsuarioLista, canActivate: [conRol('SISTEMAS')] },
  { path: '**', redirectTo: 'panel' },
];
