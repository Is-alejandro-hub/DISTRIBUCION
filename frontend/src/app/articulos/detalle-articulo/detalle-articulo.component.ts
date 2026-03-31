import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Articulo, Pedido } from '../../models/articulo.model';
import { ArticuloService } from '../../services/articulo.service';
import { PedidoService } from '../../services/pedido.service';
import { AuthService } from '../../services/auth.service';

@Component({
  standalone: false,
  selector: 'app-detalle-articulo',
  templateUrl: './detalle-articulo.component.html',
  styleUrls: ['./detalle-articulo.component.css']
})
export class DetalleArticuloComponent implements OnInit {
  articulo?: Articulo;
  errorMessage = '';
  loading = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private articuloService: ArticuloService,
    private pedidoService: PedidoService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.loadArticulo(Number(idParam));
    }
  }

  loadArticulo(id: number): void {
    this.loading = true;
    this.articuloService.getById(id).subscribe({
      next: (data) => {
        this.articulo = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'No se pudo cargar el artículo.';
        this.loading = false;
        this.cdr.detectChanges();
      },
      complete: () => {
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  editArticulo(): void {
    if (this.articulo?.id) {
      this.router.navigate([`/articulos/${this.articulo.id}/editar`]);
    }
  }

  createPedido(): void {
    if (this.articulo?.id) {
      this.router.navigate([`/articulos/${this.articulo.id}/pedidos/nuevo`]);
    }
  }

  backToList(): void {
    this.router.navigate(['/articulos']);
  }

  editPedido(pedido: Pedido): void {
    if (this.articulo?.id && pedido.id) {
      this.router.navigate([`/articulos/${this.articulo.id}/pedidos/${pedido.id}/editar`]);
    }
  }

  deletePedido(pedidoId?: number): void {
    if (!pedidoId || !this.articulo?.id) {
      return;
    }

    const confirmed = window.confirm('¿Eliminar pedido de distribución?');
    if (!confirmed) {
      return;
    }

    this.pedidoService.delete(pedidoId).subscribe({
      next: () => {
        if (this.articulo?.pedidos) {
          this.articulo = {
            ...this.articulo,
            pedidos: this.articulo.pedidos.filter(p => p.id !== pedidoId)
          };
          this.cdr.detectChanges();
        }
      },
      error: () => this.errorMessage = 'No se pudo eliminar el pedido.'
    });
  }

  hasPedidos(): boolean {
    return !!this.articulo?.pedidos?.length;
  }

  goToCatalog(): void {
    this.router.navigate(['/articulos']);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
