import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Articulo, Pedido } from '../../models/articulo.model';
import { ArticuloService } from '../../services/articulo.service';
import { PedidoService } from '../../services/pedido.service';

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
    private pedidoService: PedidoService
  ) {}

  ngOnInit(): void {
    const articuloIdParam = this.route.snapshot.paramMap.get('articuloId');
    const pedidoIdParam = this.route.snapshot.paramMap.get('pedidoId');

    if (articuloIdParam) {
      this.articuloId = Number(articuloIdParam);
      this.pedido.articuloId = this.articuloId;
      if (pedidoIdParam) {
        this.pedidoId = Number(pedidoIdParam);
        this.isEdit = true;
      }
      this.loadArticulosDisponibles();
      this.loadArticulo();
    } else {
      this.errorMessage = 'Artículo no identificado.';
    }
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

    this.loading = true;
    this.articuloService.getById(this.articuloId).subscribe({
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
      },
      error: () => {
        this.errorMessage = 'No se pudo cargar el artículo asociado.';
        this.loading = false;
      }
    });
  }

  savePedido(): void {
    this.errorMessage = '';
    if (!this.articuloId) {
      this.errorMessage = 'Artículo no válido.';
      return;
    }

    if (this.pedidoId) {
      this.pedidoService.update(this.pedidoId, this.pedido).subscribe({
        next: () => {
          const targetArticuloId = this.pedido.articuloId ?? this.articuloId;
          this.router.navigate([`/articulos/${targetArticuloId}`]);
        },
        error: () => this.errorMessage = 'No se pudo actualizar el pedido.'
      });
      return;
    }

    this.pedidoService.create(this.articuloId, this.pedido, this.getOrCreateRequestKey()).subscribe({
      next: () => {
        this.createRequestKey = '';
        this.router.navigate([`/articulos/${this.articuloId}`]);
      },
      error: () => this.errorMessage = 'No se pudo crear el pedido.'
    });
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
}
