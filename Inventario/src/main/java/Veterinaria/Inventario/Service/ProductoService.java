package Veterinaria.Inventario.Service;

import Veterinaria.Inventario.DTO.AjusteStockRequest;
import Veterinaria.Inventario.DTO.ProductoRequest;
import Veterinaria.Inventario.Exception.ProductoNoEncontradoException;
import Veterinaria.Inventario.Model.Producto;
import Veterinaria.Inventario.Repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private static final Logger log = LoggerFactory.getLogger(ProductoService.class);

    @Autowired
    private ProductoRepository productoRepository;

    public List<Producto> listarTodos() {
        log.info("Listando todos los productos activos");
        return productoRepository.findByActivoTrue();
    }

    public Producto buscarPorId(Long id) {
        log.info("Buscando producto con id: {}", id);
        return productoRepository.findById(id).orElseThrow(() -> {
            log.warn("Producto no encontrado con id: {}", id);
            return new ProductoNoEncontradoException("Producto no encontrado con id: " + id);
        });
    }

    // Productos cuyo stock ya esta en el minimo o por debajo (alerta de reposicion)
    public List<Producto> listarConStockBajo() {
        log.info("Buscando productos con stock bajo");
        return productoRepository.findByActivoTrue().stream()
                .filter(p -> p.getStockActual() <= p.getStockMinimo())
                .toList();
    }

    public Producto guardar(ProductoRequest request) {
        log.info("Guardando nuevo producto: {}", request.getNombre());

        if (productoRepository.existsByNombre(request.getNombre())) {
            log.warn("Ya existe un producto con el nombre: {}", request.getNombre());
            throw new IllegalArgumentException("Ya existe un producto con el nombre: " + request.getNombre());
        }

        Producto producto = new Producto();
        producto.setNombre(request.getNombre());
        producto.setCategoria(request.getCategoria());
        producto.setStockActual(request.getStockActual());
        producto.setStockMinimo(request.getStockMinimo());
        producto.setPrecioUnitario(request.getPrecioUnitario());
        producto.setActivo(true);

        Producto guardado = productoRepository.save(producto);
        log.info("Producto guardado con id: {}", guardado.getId());
        return guardado;
    }

    public Producto actualizar(Long id, ProductoRequest request) {
        log.info("Actualizando producto con id: {}", id);
        Producto existente = buscarPorId(id);

        existente.setNombre(request.getNombre());
        existente.setCategoria(request.getCategoria());
        existente.setStockMinimo(request.getStockMinimo());
        existente.setPrecioUnitario(request.getPrecioUnitario());
        // El stock actual se modifica solo a traves de ajustarStock, no aqui

        Producto actualizado = productoRepository.save(existente);
        log.info("Producto actualizado con id: {}", id);
        return actualizado;
    }

    /**
     * Ajusta el stock de un producto. Regla de negocio clave del microservicio:
     * el stock jamas puede quedar negativo. Si se intenta una SALIDA mayor al
     * stock disponible, se rechaza con IllegalArgumentException (400).
     */
    public Producto ajustarStock(Long id, AjusteStockRequest request) {
        log.info("Ajustando stock del producto {}: {} {}", id, request.getTipoMovimiento(), request.getCantidad());
        Producto producto = buscarPorId(id);

        if (request.getTipoMovimiento() == AjusteStockRequest.TipoMovimiento.SALIDA) {
            if (request.getCantidad() > producto.getStockActual()) {
                log.warn("Stock insuficiente para producto {}: stock actual {}, se solicito retirar {}",
                        id, producto.getStockActual(), request.getCantidad());
                throw new IllegalArgumentException(
                        "Stock insuficiente. Stock actual: " + producto.getStockActual()
                                + ", cantidad solicitada: " + request.getCantidad());
            }
            producto.setStockActual(producto.getStockActual() - request.getCantidad());
        } else {
            producto.setStockActual(producto.getStockActual() + request.getCantidad());
        }

        Producto actualizado = productoRepository.save(producto);
        log.info("Nuevo stock del producto {}: {}", id, actualizado.getStockActual());
        return actualizado;
    }

    public void eliminar(Long id) {
        log.info("Descontinuando producto con id: {}", id);
        Producto producto = buscarPorId(id);
        producto.setActivo(false);
        productoRepository.save(producto);
        log.info("Producto con id: {} marcado como inactivo", id);
    }
}
