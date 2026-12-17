export type Rol = 'SISTEMAS' | 'LOGISTICA' | 'PLANTA' | 'OPERATIVO';

export interface UsuarioSesion {
  idUsuario: number;
  username: string;
  nombres: string;
  rol: Rol;
}

export interface Usuario {
  idUsuario: number;
  username: string;
  nombres: string;
  rol: Rol;
  activo: boolean;
}

export interface UsuarioRequest {
  username: string;
  password: string;
  nombres: string;
  rol: Rol;
  activo: boolean;
}

export interface Operario {
  idOperario: number;
  dni: string;
  nombres: string;
  activo: boolean;
}

export interface OperarioRequest {
  dni: string;
  nombres: string;
  activo: boolean;
}

export interface Quimico {
  idQuimico: number;
  codigo: string;
  nombre: string;
  marca: string;
  litrosPorGalon: number;
  kgPorGalon: number;
  stockKg: number;
  stockMinimoKg: number;
  leadTimeDias: number;
}

export interface QuimicoRequest {
  codigo: string;
  nombre: string;
  marca: string;
  litrosPorGalon: number;
  kgPorGalon: number;
  stockMinimoKg: number;
  leadTimeDias: number;
}

export interface IngresoDetalle {
  idQuimico: number;
  quimico: string;
  galones: number;
  kg: number;
}

export interface Ingreso {
  idIngreso: number;
  numeroGuia: string;
  fechaHora: string;
  usuario: string;
  observacion: string | null;
  totalGalones: number;
  totalKg: number;
  detalles: IngresoDetalle[];
}

export interface IngresoRequest {
  numeroGuia: string;
  observacion: string;
  detalles: { idQuimico: number; galones: number }[];
}

export interface Consumo {
  idConsumo: number;
  fechaHora: string;
  turno: string;
  idQuimico: number;
  quimico: string;
  dni: string;
  operario: string;
  kg: number;
  stockKg: number;
}

export interface ConsumoRequest {
  dni: string;
  idQuimico: number;
  kg: number;
}

export interface Historial {
  idHistorial: number;
  fechaHora: string;
  username: string;
  usuario: string;
  rol: Rol;
  modulo: 'INGRESO' | 'CONSUMO';
  accion: 'EDITO' | 'ELIMINO';
  idRegistro: number;
  detalle: string;
}

export interface PanelQuimico {
  idQuimico: number;
  codigo: string;
  nombre: string;
  stockKg: number;
  stockGalones: number;
  stockMinimoKg: number;
  leadTimeDias: number;
  consumoDiarioKg: number;
  puntoPedidoKg: number;
  diasCobertura: number | null;
  estado: 'VERDE' | 'AMARILLO' | 'ROJO';
  ingresadoKg: number;
  consumidoKg: number;
  consumoManana: number;
  consumoTarde: number;
  consumoNoche: number;
}
