import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { AuthRequest } from '../models/auth-request';
import { AuthResponse } from '../models/auth-response';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  constructor(private http: HttpClient) {}

  login(request: AuthRequest) {
    return this.http.post<AuthResponse>(`${environment.authApiUrl}/login`, request);
  }

  register(formData: FormData) {
    return this.http.post<any>(`${environment.authApiUrl}/register`, formData);
  }

  getCatalogs() {
    return this.http.get<any>(environment.catalogApiUrl);
  }

  createCatalog(payload: any) {
    return this.http.post<any>(environment.catalogApiUrl, payload);
  }

  getCart(cartId: number) {
    return this.http.get<any>(`${environment.cartApiUrl}/${cartId}`);
  }

  addCartItem(payload: any) {
    return this.http.post<any>(`${environment.cartApiUrl}`, payload);
  }

  updateCartItem(cartId: number, payload: any) {
    return this.http.put<any>(`${environment.cartApiUrl}/${cartId}`, payload);
  }

  checkoutCart(cartId: number) {
    return this.http.post<any>(`${environment.cartApiUrl}/${cartId}/checkout`, null);
  }

  getOrders() {
    return this.http.get<any>(environment.orderApiUrl);
  }

  checkoutOrder(payload: any) {
    return this.http.post<any>(`${environment.orderApiUrl}/checkout`, payload);
  }

  finalizeOrder(payload: any) {
    return this.http.post<any>(environment.orderApiUrl, payload);
  }

  getOrderStatus(orderId: number) {
    return this.http.get<any>(`${environment.orderApiUrl}/${orderId}/status`);
  }

  addTracking(orderId: number, payload: any) {
    return this.http.put<any>(`${environment.orderApiUrl}/${orderId}/tracking`, payload);
  }

  cancelOrder(orderId: number) {
    return this.http.post<any>(`${environment.orderApiUrl}/${orderId}/cancel`, null);
  }

  initiateReturn(orderId: number, payload: any) {
    return this.http.post<any>(`${environment.orderApiUrl}/${orderId}/returns`, payload);
  }

  getReturnStatus(orderId: number) {
    return this.http.get<any>(`${environment.orderApiUrl}/${orderId}/returns`);
  }
}
