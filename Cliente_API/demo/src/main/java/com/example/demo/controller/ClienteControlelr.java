package com.example.demo.controller;

import com.example.demo.dto.Product;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ClienteControlelr {

    @Value("${api.server.url}")
    private String apiServerUrl;

    @GetMapping({"", "/"})
    public String listarProductos(Model model) {

        RestTemplate restTemplate = new RestTemplate();

        try {
            String url = apiServerUrl + "/product";

            ResponseEntity<List<Product>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Product>>() {}
            );

            List<Product> productos = response.getBody();
            model.addAttribute("productos", productos);
            model.addAttribute("mostrarTabla", true);

        } catch (Exception e) {
            model.addAttribute("error", "Error al conectar con el servidor: " + e.getMessage());
            model.addAttribute("mostrarTabla", false);
        }

        return "productos";
    }

    @PostMapping("/buscar")
    public String buscarProducto(@RequestParam("productId") String productId, Model model) {

        RestTemplate restTemplate = new RestTemplate();

        try {
            String urlListar = apiServerUrl + "/product";
            ResponseEntity<List<Product>> responseListar = restTemplate.exchange(
                    urlListar,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Product>>() {}
            );
            List<Product> productos = responseListar.getBody();
            model.addAttribute("productos", productos);
            model.addAttribute("mostrarTabla", true);
        } catch (Exception e) {
            model.addAttribute("mostrarTabla", false);
        }

        try {
            String url = apiServerUrl + "/product/" + productId;

            ResponseEntity<HashMap<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<HashMap<String, Object>>() {}
            );

            HashMap<String, Object> responseBody = response.getBody();

            if (responseBody != null && "success".equals(responseBody.get("result"))) {
                Map<String, Object> productMap = (Map<String, Object>) responseBody.get("product");
                Product productoEncontrado = mapToProduct(productMap);

                model.addAttribute("productoEncontrado", productoEncontrado);
                model.addAttribute("successMessage", "Producto encontrado exitosamente");
            } else {
                model.addAttribute("errorMessage", "Producto no encontrado");
            }

        } catch (HttpClientErrorException.BadRequest e) {
            // Error 400 - ID inválido o producto no existe
            model.addAttribute("errorMessage", "El ID proporcionado no es válido o el producto no existe");
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error al buscar el producto: " + e.getMessage());
        }

        return "productos";
    }

    private Product mapToProduct(Map<String, Object> map) {
        Product product = new Product();

        if (map.get("productId") != null) {
            product.setProductId((Integer) map.get("productId"));
        }
        if (map.get("productName") != null) {
            product.setProductName((String) map.get("productName"));
        }
        if (map.get("supplierId") != null) {
            product.setSupplierId((Integer) map.get("supplierId"));
        }
        if (map.get("categoryId") != null) {
            product.setCategoryId((Integer) map.get("categoryId"));
        }
        if (map.get("quantityPerUnit") != null) {
            product.setQuantityPerUnit((String) map.get("quantityPerUnit"));
        }
        if (map.get("unitPrice") != null) {
            product.setUnitPrice(new java.math.BigDecimal(map.get("unitPrice").toString()));
        }
        if (map.get("unitsInStock") != null) {
            product.setUnitsInStock((Integer) map.get("unitsInStock"));
        }
        if (map.get("unitsOnOrder") != null) {
            product.setUnitsOnOrder((Integer) map.get("unitsOnOrder"));
        }
        if (map.get("reorderLevel") != null) {
            product.setReorderLevel((Integer) map.get("reorderLevel"));
        }
        if (map.get("discontinued") != null) {
            product.setDiscontinued((Boolean) map.get("discontinued"));
        }

        return product;
    }
}