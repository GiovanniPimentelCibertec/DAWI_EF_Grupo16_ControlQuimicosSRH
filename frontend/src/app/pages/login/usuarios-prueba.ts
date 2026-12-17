export interface UsuarioPrueba {
  rol: string;
  username: string;
  password: string;
}

export const USUARIOS_PRUEBA: UsuarioPrueba[] = [
  { rol: 'Sistemas', username: 'sistemas', password: 'Sistemas2026' },
  { rol: 'Logística', username: 'logistica', password: 'Logistica2026' },
  { rol: 'Planta', username: 'planta', password: 'Planta2026' },
  { rol: 'Lavandería', username: 'lavanderia', password: 'Lavanderia2026' },
];
