export interface LoginRequest {
  email: string;
  password: string;
}

export interface Usuario {
  id: number;
  email: string;
  nombre: string;
  rol: string;
}

export interface RegistroRequest {
  nombre: string;
  email: string;
  password: string;
}