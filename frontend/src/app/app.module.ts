import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterModule, Routes } from '@angular/router';

import { AppComponent } from './app.component';
import { LoginComponent } from './login/login.component';
import { AuthInterceptor } from './interceptors/auth.interceptor';
import { ListaArticulosComponent } from './articulos/lista-articulos/lista-articulos.component';
import { FormArticuloComponent } from './articulos/form-articulo/form-articulo.component';
import { DetalleArticuloComponent } from './articulos/detalle-articulo/detalle-articulo.component';
import { FormPedidoComponent } from './pedidos/form-pedido/form-pedido.component';
import { AuthGuard } from './guards/auth.guard';

const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'articulos', component: ListaArticulosComponent, canActivate: [AuthGuard] },
  { path: 'articulos/nuevo', component: FormArticuloComponent, canActivate: [AuthGuard] },
  { path: 'articulos/:id/editar', component: FormArticuloComponent, canActivate: [AuthGuard] },
  { path: 'articulos/:id', component: DetalleArticuloComponent, canActivate: [AuthGuard] },
  { path: 'articulos/:articuloId/pedidos/nuevo', component: FormPedidoComponent, canActivate: [AuthGuard] },
  { path: 'articulos/:articuloId/pedidos/:pedidoId/editar', component: FormPedidoComponent, canActivate: [AuthGuard] },
  { path: '**', redirectTo: '/login' }
];

@NgModule({
  imports: [
    BrowserModule,
    FormsModule,
    HttpClientModule,
    RouterModule.forRoot(routes)
  ],
  declarations: [
    AppComponent,
    LoginComponent,
    ListaArticulosComponent,
    FormArticuloComponent,
    DetalleArticuloComponent,
    FormPedidoComponent
  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule {}
