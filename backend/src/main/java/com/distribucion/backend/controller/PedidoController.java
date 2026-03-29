package com.distribucion.backend.controller;

import com.distribucion.backend.dto.PedidoDistribucionDTO;
import com.distribucion.backend.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @PostMapping("/articulos/{id}/pedidos")
    public ResponseEntity<PedidoDistribucionDTO> createPedido(
            @PathVariable Long id,
            @Valid @RequestBody PedidoDistribucionDTO pedidoDTO,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        PedidoDistribucionDTO nuevoPedido = pedidoService.createPedido(id, pedidoDTO, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPedido);
    }

    @PutMapping("/pedidos/{id}")
    public ResponseEntity<PedidoDistribucionDTO> updatePedido(@PathVariable Long id, @Valid @RequestBody PedidoDistribucionDTO pedidoDTO) {
        PedidoDistribucionDTO pedidoActualizado = pedidoService.updatePedido(id, pedidoDTO);
        return ResponseEntity.ok(pedidoActualizado);
    }

    @DeleteMapping("/pedidos/{id}")
    public ResponseEntity<String> deletePedido(@PathVariable Long id) {
        pedidoService.deletePedido(id);
        return ResponseEntity.ok("Pedido eliminado exitosamente");
    }

    @PutMapping("/pedidos/{pedidoId}/reasignar/{nuevoArticuloId}")
    public ResponseEntity<PedidoDistribucionDTO> reassignPedido(@PathVariable Long pedidoId, @PathVariable Long nuevoArticuloId) {
        PedidoDistribucionDTO pedidoReasignado = pedidoService.reassignPedido(pedidoId, nuevoArticuloId);
        return ResponseEntity.ok(pedidoReasignado);
    }
}