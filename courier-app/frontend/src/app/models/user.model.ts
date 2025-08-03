export interface User {
  id: number;
  customerId: string;
  customerName: string;
  email: string;
  mobileNumber: string;
  countryCode: string;
  address: string;
  role: UserRole;
  preferences?: string;
  active: boolean;
  createdAt: Date;
  updatedAt: Date;
}

export enum UserRole {
  CUSTOMER = 'CUSTOMER',
  OFFICER = 'OFFICER'
}

export interface UserRegistration {
  customerName: string;
  email: string;
  mobileNumber: string;
  countryCode: string;
  address: string;
  password: string;
  confirmPassword: string;
  preferences?: string;
}

export interface LoginRequest {
  customerId: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  customerId: string;
  customerName: string;
  role: string;
  email: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data?: T;
  timestamp: Date;
}