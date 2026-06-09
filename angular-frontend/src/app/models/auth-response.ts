import { UserInfo } from './user-info';

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  userInfo: UserInfo;
}
