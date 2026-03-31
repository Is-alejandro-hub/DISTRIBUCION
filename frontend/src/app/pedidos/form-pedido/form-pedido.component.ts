import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Articulo, Pedido } from '../../models/articulo.model';
import { ArticuloService } from '../../services/articulo.service';
import { PedidoService } from '../../services/pedido.service';
import { AuthService } from '../../services/auth.service';
import { NgForm } from '@angular/forms';
import { finalize, timeout } from 'rxjs/operators';

@Component({
  standalone: false,
  selector: 'app-form-pedido',
  templateUrl: './form-pedido.component.html',
  styleUrls: ['./form-pedido.component.css']
})
export class FormPedidoComponent implements OnInit {
  articuloId = 0;
  pedidoId?: number;
  isEdit = false;
  articulosDisponibles: Articulo[] = [];
  pedido: Pedido = {
    fechaDistribucion: '',
    tiendaDestino: '',
    cantidadPiezas: 0,
    estatus: 'PENDIENTE'
  };
  articulo?: Articulo;
  errorMessage = '';
  loading = false;
  isSubmitting = false;
  createRequestKey = '';
  estatusOptions = [
    { value: 'PENDIENTE', label: 'Pendiente' },
    { value: 'EN_PROCESO', label: 'En proceso' },
    { value: 'COMPLETADO', label: 'Completado' },
    { value: 'CANCELADO', label: 'Cancelado' }
  ];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private articuloService: ArticuloService,
    private pedidoService: PedidoService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.errorMessage = '';
      this.loading = false;
      this.pedidoId = undefined;
      this.isEdit = false;

      this.pedido = {
        fechaDistribucion: '',
        tiendaDestino: '',
        cantidadPiezas: 0,
        estatus: 'PENDIENTE'
      };

      const articuloIdParam = params.get('articuloId');
      const pedidoIdParam = params.get('pedidoId');

      if (!articuloIdParam) {
        this.errorMessage = 'Artículo no identificado.';
        return;
      }

      this.articuloId = Number(articuloIdParam);
      this.pedido.articuloId = this.articuloId;

      if (pedidoIdParam) {
        this.pedidoId = Number(pedidoIdParam);
        this.isEdit = true;
      }

      this.loadArticulosDisponibles();
      this.loadArticulo();
    });
  }

  loadArticulosDisponibles(): void {
    this.articuloService.getAll().subscribe({
      next: (data) => {
        this.articulosDisponibles = data;
      },
      error: () => {
        this.errorMessage = 'No se pudo cargar el catálogo para reasignar.';
      }
    });
  }

  loadArticulo(): void {
    if (!this.articuloId) {
      return;
    }

    if (this.isEdit) {
      this.loading = true;
      this.cdr.detectChanges();
    }

    this.articuloService.getById(this.articuloId).pipe(
      timeout(10000)
    ).subscribe({
      next: (data) => {
        this.articulo = data;
        if (this.pedidoId && this.articulo?.pedidos) {
          const pedido = this.articulo.pedidos.find((item) => item.id === this.pedidoId);
          if (pedido) {
            this.pedido = { ...pedido };
            this.pedido.articuloId = this.articuloId;
          } else {
            this.errorMessage = 'No se encontró el pedido seleccionado.';
          }
        }
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = this.isEdit
          ? 'No se pudo cargar la informacion del pedido. Intenta nuevamente.'
          : 'No se pudo cargar informacion del articulo (puedes continuar creando el pedido).';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  savePedido(form?: NgForm): void {
    this.errorMessage = '';

    if (form?.invalid) {
      form.control.markAllAsTouched();
      this.errorMessage = 'Completa los campos obligatorios antes de guardar.';
      return;
    }

    if (this.isSubmitting) {
      return;
    }

    if (!this.articuloId) {
      this.errorMessage = 'Artículo no válido.';
      return;
    }

    this.isSubmitting = true;

    if (this.pedidoId) {
      this.pedidoService.update(this.pedidoId, this.pedido).pipe(
        finalize(() => {
          this.isSubmitting = false;
        })
      ).subscribe({
        next: () => {
          const targetArticuloId = this.pedido.articuloId ?? this.articuloId;
          this.router.navigate([`/articulos/${targetArticuloId}`]);
        },
        error: (error) => this.errorMessage = this.buildRequestError(error, 'No se pudo actualizar el pedido.')
      });
      return;
    }

    this.pedidoService.create(this.articuloId, this.pedido, this.getOrCreateRequestKey()).pipe(
      finalize(() => {
        this.isSubmitting = false;
      })
    ).subscribe({
      next: () => {
        this.createRequestKey = '';
        this.router.navigate([`/articulos/${this.articuloId}`]);
      },
      error: (error) => this.errorMessage = this.buildRequestError(error, 'No se pudo crear el pedido.')
    });
  }

  private buildRequestError(error: any, fallback: string): string {
    if (error?.error?.message) {
      return error.error.message;
    }
    if (error?.error?.error) {
      return error.error.error;
    }
    return fallback;
  }

  private getOrCreateRequestKey(): string {
    if (!this.createRequestKey) {
      if (typeof crypto !== 'undefined' && 'randomUUID' in crypto) {
        this.createRequestKey = crypto.randomUUID();
      } else {
        this.createRequestKey = `pedido-${Date.now()}-${Math.random().toString(36).slice(2, 12)}`;
      }
    }
    return this.createRequestKey;
  }

  cancel(): void {
    this.router.navigate([`/articulos/${this.articuloId}`]);
  }

  goToCatalog(): void {
    this.router.navigate(['/articulos']);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
