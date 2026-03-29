export interface Articulo {
  id?: number;
  sku: string;
  descripcion: string;
  familia: string;
  fechaCreacion?: string;
  pedidos?: Pedido[];
}

export interface Pedido {
  id?: number;
  articuloId?: number;
  articuloSku?: string;
  articuloDescripcion?: string;
  fechaDistribucion: string;
  tiendaDestino: string;
  cantidadPiezas: number;
  estatus: string;
  fechaCreacion?: string;
}