package com.tiendacerca.repository;

import com.tiendacerca.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad {@link Producto}.
 *
 * <p>Extiende {@link JpaRepository} para heredar las operaciones CRUD
 * estandar: save(), findById(), findAll(), deleteById(), etc.
 * Los metodos adicionales aprovechan la convencion de nombres de
 * Spring Data para generar consultas SQL automaticamente.</p>
 *
 * @author TiendaCerca Dev Team
 * @version 1.0
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /**
     * Busca todos los productos que pertenezcan a una categoria dada,
     * ignorando mayusculas y minusculas en la comparacion.
     *
     * @param categoria nombre de la categoria a filtrar
     * @return lista de productos de esa categoria
     */
    List<Producto> findByCategoriaIgnoreCase(String categoria);

    /**
     * Busca un producto por su codigo de referencia unico (SKU).
     *
     * @param codigoReferencia el codigo SKU del producto
     * @return un Optional con el producto si existe, o vacio si no
     */
    Optional<Producto> findByCodigoReferencia(String codigoReferencia);

    /**
     * Recupera unicamente los productos marcados como activos,
     * ordenados alfabeticamente por nombre.
     *
     * @return lista de productos activos ordenados por nombre
     */
    List<Producto> findByActivoTrueOrderByNombreAsc();

    /**
     * Busca productos cuyo nombre contenga el texto indicado,
     * sin distinguir entre mayusculas y minusculas.
     *
     * @param nombre fragmento de texto a buscar en el nombre
     * @return lista de productos que coincidan con la busqueda
     */
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Consulta personalizada JPQL para obtener todos los productos
     * cuyo stock sea inferior al umbral indicado.
     * Util para alertas de reabastecimiento.
     *
     * @param umbral cantidad minima de stock aceptable
     * @return lista de productos con stock bajo
     */
    @Query("SELECT p FROM Producto p WHERE p.stock < :umbral AND p.activo = true")
    List<Producto> findProductosConStockBajo(@Param("umbral") Integer umbral);
}
