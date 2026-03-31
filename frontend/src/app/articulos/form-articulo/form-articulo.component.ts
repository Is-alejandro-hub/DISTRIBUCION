import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Articulo } from '../../models/articulo.model';
import { ArticuloService } from '../../services/articulo.service';
import { AuthService } from '../../services/auth.service';
import { finalize, timeout } from 'rxjs/operators';

@Component({
  standalone: false,
  selector: 'app-form-articulo',
  templateUrl: './form-articulo.component.html',
  styleUrls: ['./form-articulo.component.css']
})
export class FormArticuloComponent implements OnInit {
  articulo: Articulo = {
    sku: '',
    descripcion: '',
    familia: ''
  };
  isEdit = false;
  errorMessage = '';
  loading = false;
  private editArticuloId?: number;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private articuloService: ArticuloService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.errorMessage = '';
      this.loading = false;

      const idParam = params.get('id');
      this.isEdit = !!idParam;

      if (!idParam) {
        this.editArticuloId = undefined;
        this.articulo = {
          sku: '',
          descripcion: '',
          familia: ''
        };
        return;
      }

      const id = Number(idParam);
      if (!Number.isFinite(id) || id <= 0) {
        this.errorMessage = 'ID de articulo invalido.';
        return;
      }

      this.editArticuloId = id;
      this.loadArticulo(id);
    });
  }

  loadArticulo(id: number): void {
    this.loading = true;
    this.articuloService.getById(id).pipe(
      timeout(10000),
      finalize(() => {
        this.loading = false;
      })
    ).subscribe({
      next: (data) => {
        this.articulo = data;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'No se pudo cargar el articulo. Intenta nuevamente.';
        this.loading = false;
      }
    });
  }

  saveArticulo(): void {
    this.errorMessage = '';
    if (this.isEdit && this.articulo.id) {
      this.articuloService.update(this.articulo.id, this.articulo).subscribe({
        next: () => this.router.navigate(['/articulos']),
        error: () => this.errorMessage = 'No se pudo actualizar el artículo.'
      });
      return;
    }

    this.articuloService.create(this.articulo).subscribe({
      next: () => this.router.navigate(['/articulos']),
      error: () => this.errorMessage = 'No se pudo crear el artículo.'
    });
  }

  cancel(): void {
    this.router.navigate(['/articulos']);
  }

  goToCatalog(): void {
    this.router.navigate(['/articulos']);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  retryLoad(): void {
    if (this.isEdit && this.editArticuloId) {
      this.loadArticulo(this.editArticuloId);
    }
  }
}
