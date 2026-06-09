export interface UserInfo {
  id: number;
  fullname: string;
  username: string;
  email: string;
  phone?: string;
  gender?: string;
  avatar?: string;
  roles?: string[];
}
