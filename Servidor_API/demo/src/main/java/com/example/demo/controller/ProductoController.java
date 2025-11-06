package com.example.demo.controller;

import com.example.demo.entity.Producp;
import com.example.demo.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin
public class ProductoController {

    final ProductRepository productRepository;

    public ProductoController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    @GetMapping(value = "/product", produces = MediaType.APPLICATION_JSON_VALUE + "; charset=utf-8")
    public List<Producp> listarProductos() {
        return productRepository.findAll();
    }

    @GetMapping(value = "/product/{id}", produces = MediaType.APPLICATION_JSON_VALUE + "; charset=utf-8")
    public ResponseEntity<HashMap<String, Object>> obtenerProductoPorId(@PathVariable("id") String idStr) {

        HashMap<String, Object> responseJson = new HashMap<>();

        try {
            int id = Integer.parseInt(idStr);
            Optional<Producp> optProduct = productRepository.findById(id);

            if (optProduct.isPresent()) {
                responseJson.put("result", "success");
                responseJson.put("product", optProduct.get());
                return ResponseEntity.ok(responseJson);
            } else {
                responseJson.put("result", "failure");
                responseJson.put("msg", "Producto no encontrado");
                return ResponseEntity.badRequest().body(responseJson);
            }

        } catch (NumberFormatException e) {
            responseJson.put("result", "failure");
            responseJson.put("msg", "El ID debe ser un número entero positivo");
            return ResponseEntity.badRequest().body(responseJson);
        }
    }

    @PostMapping(value = "/product", produces = MediaType.APPLICATION_JSON_VALUE + "; charset=utf-8")
    public ResponseEntity<HashMap<String, Object>> guardarProducto(
            @RequestBody Producp producp,
            @RequestParam(value = "fetchId", required = false) boolean fetchId) {

        HashMap<String, Object> responseMap = new HashMap<>();

        productRepository.save(producp);

        if (fetchId) {
            responseMap.put("id", producp.getProductId());
        }

        responseMap.put("estado", "creado");
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMap);
    }

    @PutMapping(value = "/product", produces = MediaType.APPLICATION_JSON_VALUE + "; charset=utf-8")
    public ResponseEntity<HashMap<String, Object>> actualizarProducto(@RequestBody Producp producp) {

        HashMap<String, Object> responseMap = new HashMap<>();

        if (producp.getProductId() != null && producp.getProductId() > 0) {
            Optional<Producp> opt = productRepository.findById(producp.getProductId());

            if (opt.isPresent()) {
                productRepository.save(producp);
                responseMap.put("estado", "actualizado");
                return ResponseEntity.ok(responseMap);
            } else {
                responseMap.put("estado", "error");
                responseMap.put("msg", "El producto a actualizar no existe");
                return ResponseEntity.badRequest().body(responseMap);
            }
        } else {
            responseMap.put("estado", "error");
            responseMap.put("msg", "Debe enviar un ID");
            return ResponseEntity.badRequest().body(responseMap);
        }
    }

    @DeleteMapping(value = "/product/{id}", produces = MediaType.APPLICATION_JSON_VALUE + "; charset=utf-8")
    public ResponseEntity<HashMap<String, Object>> borrarProducto(@PathVariable("id") String idStr) {

        HashMap<String, Object> responseMap = new HashMap<>();

        try {
            int id = Integer.parseInt(idStr);

            if (productRepository.existsById(id)) {
                productRepository.deleteById(id);
                responseMap.put("estado", "Borrado exitoso");
                return ResponseEntity.ok(responseMap);
            } else {
                responseMap.put("estado", "error");
                responseMap.put("msg", "No se encontró el producto con id: " + id);
                return ResponseEntity.badRequest().body(responseMap);
            }

        } catch (NumberFormatException ex) {
            responseMap.put("estado", "error");
            responseMap.put("msg", "El ID debe ser un número");
            return ResponseEntity.badRequest().body(responseMap);
        }
    }

    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<HashMap<String, String>> gestionExcepcion() {

        HashMap<String, String> responseMap = new HashMap<>();
        responseMap.put("estado", "error");
        responseMap.put("msg", "Debe enviar un producto");

        return ResponseEntity.badRequest().body(responseMap);
    }
}