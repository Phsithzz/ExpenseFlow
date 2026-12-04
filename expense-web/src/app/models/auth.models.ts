export interface User {
  email: string;
  name: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  name: string;
  password: string;
}

/** What POST /api/auth/login returns: a bearer token, its lifetime in seconds, and the user. */
export interface AuthSession {
  token: string;
  expiresIn: number;
  email: string;
  name: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  /** Field name -> reason, only on a 400 for invalid input. */
  errors?: Record<string, string>;
}
