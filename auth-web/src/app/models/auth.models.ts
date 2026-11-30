export interface User {
  email: string;
  name: string;
}

export interface LoginRequest {
  userId: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  name: string;
  password: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}
