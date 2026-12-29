export type Rol = 'USER' | 'ADMIN';
export type Prioridad = 'BAJA' | 'MEDIA' | 'ALTA';
export type EstadoTicket = 'ABIERTO' | 'EN_PROCESO' | 'CERRADO';

export interface Mensaje {
  mensaje: string;
}

export interface Sesion {
  token: string;
  nombre: string;
  email: string;
  rol: Rol;
}

export interface NuevoTicket {
  titulo: string;
  descripcion: string;
  prioridad: Prioridad;
}

export interface Ticket extends NuevoTicket {
  id: number;
  estado: EstadoTicket;
  creador: string;
  asignado: string | null;
  fechaCreacion: string;
  fechaActualizacion: string;
}

export const NOMBRE_ESTADO: Record<EstadoTicket, string> = {
  ABIERTO: 'Abierto',
  EN_PROCESO: 'En proceso',
  CERRADO: 'Cerrado'
};

export const NOMBRE_PRIORIDAD: Record<Prioridad, string> = {
  BAJA: 'Baja',
  MEDIA: 'Media',
  ALTA: 'Alta'
};
