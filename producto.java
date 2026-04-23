package com.tiendacerca.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa un producto en el inventario de TiendaCerca.
 *
 * <p>Esta clase se mapea directamente a la tabla {@code productos} en la
 * base de datos MySQL. Utiliza Lombok para la generacion automatica de
 * getters, setters, constructores y el metodo toString.</p>
 *
 * @author TiendaCerca Dev Team
 * @version 1.0
 */
@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    /**
     * Identificador unico del producto. Generado automaticamente
     * por la base de datos mediante una estrategia de identidad.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre descriptivo del producto. No puede ser nulo ni vacio,
     * y tiene una longitud maxima de 150 caracteres.
     */
    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    /**
     * Descripcion detallada del producto. Campo opcional,
     * mapeado a una columna TEXT para soportar textos largos.
     */
    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    /**
     * Codigo de referencia interno unico del producto (SKU).
     * Permite identificar el producto en el sistema sin usar el ID.
     */
    @NotBlank(message = "El codigo de referencia es obligatorio")
    @Column(name = "codigo_referencia", unique = true, nullable = false, length = 50)
    private String codigoReferencia;

    /**
     * Precio de venta unitario del producto. Debe ser un valor
     * positivo con hasta 10 digitos enteros y 2 decimales.
     */
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false,
                message = "El precio debe ser mayor que cero")
    @Digits(integer = 10, fraction = 2,
            message = "El precio debe tener maximo 10 enteros y 2 decimales")
    @Column(name = "precio", nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    /**
     * Cantidad de unidades disponibles en inventario.
     * No puede ser un valor negativo.
     */
    @NotNull(message = "La cantidad en stock es obligatoria")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(name = "stock", nullable = false)
    private Integer stock;

    /**
     * Categoria a la que pertenece el producto (ej: Lacteos,
     * Aseo, Bebidas). Facilita la busqueda y filtracion.
     */
    @Column(name = "categoria", length = 80)
    private String categoria;

    /**
     * Indica si el producto esta activo (disponible para la venta)
     * o inactivo (descontinuado o temporalmente no disponible).
     * Por defecto se crea como activo.
     */
    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    /**
     * Fecha y hora en que se registro el producto en el sistema.
     * Se asigna automaticamente al momento de la creacion
     * y no puede modificarse posteriormente.
     */
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Metodo del ciclo de vida JPA que se ejecuta antes de persistir
     * la entidad por primera vez. Asigna automaticamente la fecha
     * de creacion con la fecha y hora actual del servidor.
     */
    @PrePersist
    protected void onCrear() {
        this.fechaCreacion = LocalDateTime.now();
    }
}
