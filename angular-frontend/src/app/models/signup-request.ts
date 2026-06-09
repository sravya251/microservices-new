export interface SignUpRequest {
  fullname: string;
  username: string;
  password: string;
  email?: string;
  gender?: string;
  phone?: string;
  role?: string;
}
