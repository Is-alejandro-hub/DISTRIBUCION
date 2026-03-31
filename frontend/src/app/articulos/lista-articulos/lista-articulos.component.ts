import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { Router } from '@angular/router';
import { Articulo } from '../../models/articulo.model';
import { ArticuloService } from '../../services/articulo.service';
import { AuthService } from '../../services/auth.service';

@Component({
  standalone: false,
  selector: 'app-lista-articulos',
  templateUrl: './lista-articulos.component.html',
  styleUrls: ['./lista-articulos.component.css']
})
export class ListaArticulosComponent implements OnInit {
  articulos: Articulo[] = [];
  errorMessage = '';
  loading = false;
  totalArticulos = 0;
  totalCategorias = 0;
  stockBajo = 0;

  constructor(
    private articuloService: ArticuloService,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadArticulos();
  }

  loadArticulos(): void {
    this.loading = true;
    this.articuloService.getAll().subscribe({
      next: (data) => {
        this.articulos = data;
        this.recalculateMetrics();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'No se pudo cargar el catálogo de artículos.';
        this.loading = false;
        this.cdr.detectChanges();
      },
      complete: () => {
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  createArticulo(): void {
    this.router.navigate(['/articulos/nuevo']);
  }

  viewArticulo(id?: number): void {
    if (id) {
      this.router.navigate([`/articulos/${id}`]);
    }
  }

  editArticulo(id?: number): void {
    if (id) {
      this.router.navigate([`/articulos/${id}/editar`]);
    }
  }

  deleteArticulo(id?: number): void {
    if (!id) {
      return;
    }

    const confirmed = window.confirm('¿Deseas eliminar este artículo y todos sus pedidos asociados?');
    if (!confirmed) {
      return;
    }

    this.articuloService.delete(id).subscribe({
      next: () => {
        this.articulos = this.articulos.filter((item) => item.id !== id);
        this.recalculateMetrics();
        this.cdr.detectChanges();
      },
      error: () => this.errorMessage = 'No se pudo eliminar el artículo.'
    });
  }

  private recalculateMetrics(): void {
    this.totalArticulos = this.articulos.length;
    this.totalCategorias = new Set(this.articulos.map((item) => item.familia)).size;
    this.stockBajo = this.articulos.filter((item) => (item.pedidos ?? []).length === 0).length;
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  goToCatalog(): void {
    this.router.navigate(['/articulos']);
  }
}
