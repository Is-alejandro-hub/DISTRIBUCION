import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Articulo } from '../../models/articulo.model';
import { ArticuloService } from '../../services/articulo.service';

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

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private articuloService: ArticuloService
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      this.isEdit = true;
      this.loadArticulo(id);
    }
  }

  loadArticulo(id: number): void {
    this.loading = true;
    this.articuloService.getById(id).subscribe({
      next: (data) => {
        this.articulo = data;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'No se encontró el artículo solicitado.';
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
}
