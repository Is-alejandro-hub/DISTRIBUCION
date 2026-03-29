import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Pedido } from '../models/articulo.model';

@Injectable({
  providedIn: 'root'
})
export class PedidoService {
  private apiUrl = 'http://localhost:8081/api';

  constructor(private http: HttpClient) {}

  create(articuloId: number, pedido: Pedido, idempotencyKey?: string): Observable<Pedido> {
    const requestKey = idempotencyKey ?? this.buildIdempotencyKey();
    const headers = new HttpHeaders({
      'Idempotency-Key': requestKey
    });

    return this.http.post<Pedido>(`${this.apiUrl}/articulos/${articuloId}/pedidos`, pedido, { headers });
  }

  update(pedidoId: number, pedido: Pedido): Observable<Pedido> {
    return this.http.put<Pedido>(`${this.apiUrl}/pedidos/${pedidoId}`, pedido);
  }

  delete(pedidoId: number): Observable<string> {
    return this.http.delete<string>(`${this.apiUrl}/pedidos/${pedidoId}`);
  }

  reassign(pedidoId: number, nuevoArticuloId: number): Observable<Pedido> {
    return this.http.put<Pedido>(`${this.apiUrl}/pedidos/${pedidoId}/reasignar/${nuevoArticuloId}`, {});
  }

  private buildIdempotencyKey(): string {
    if (typeof crypto !== 'undefined' && 'randomUUID' in crypto) {
      return crypto.randomUUID();
    }
    return `pedido-${Date.now()}-${Math.random().toString(36).slice(2, 12)}`;
  }
}