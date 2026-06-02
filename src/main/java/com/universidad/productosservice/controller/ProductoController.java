package com.universidad.productosservice.controller;

import com.universidad.productosservice.domain.Producto;
import com.universidad.productosservice.service.ProductoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @PostMapping
    public Producto crear(@RequestParam String nombre,
                          @RequestParam Double precio,
                          @RequestParam Integer stock,
                          @RequestParam(required = false) String categoria,
                          @RequestParam(defaultValue = "true") boolean activo,
                          @RequestParam(required = false) String proveedor) {
        return service.procesarProducto(nombre, precio, stock, categoria, activo, proveedor);
    }

    @GetMapping
    public List<Producto> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Producto buscar(@PathVariable Long id) {
        return service.buscar(id); // Bug heredado: puede retornar null → 200 vacío en lugar de 404
    }
}
