package com.tiendacerca.controller;

import com.tiendacerca.entity.Producto;
import com.tiendacerca.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

/**
 * Controlador MVC para el modulo de Gestion de Productos.
 *
 * <p>Maneja todas las solicitudes HTTP relacionadas con productos
 * bajo el prefijo de ruta {@code /productos}. Interactua con
 * {@link ProductoService} para ejecutar la logica de negocio y
 * prepara el modelo de datos que sera renderizado por las
 * plantillas Thymeleaf.</p>
 *
 * @author TiendaCerca Dev Team
 * @version 1.0
 */
@Controller
@RequestMapping("/productos")
public class ProductoController {

 /** Servicio de negocio inyectado por constructor. */
 private final ProductoService productoService;

 /**
 * Constructor con inyeccion de la dependencia del servicio.
 *
 * @param productoService implementacion del servicio de productos
 */
 @Autowired
 public ProductoController(ProductoService productoService) {
 this.productoService = productoService;
 }

 // =========================================================
 // READ - Listar todos los productos
 // =========================================================

 /**
 * Muestra la lista completa de productos registrados en el sistema.
 * Ruta: GET /productos
 *
 * @param modelo objeto Model de Spring MVC para pasar datos a la vista
 * @return nombre de la plantilla Thymeleaf a renderizar
 */
 @GetMapping
 public String listarProductos(Model modelo) {
 List<Producto> productos = productoService.listarTodos();
 modelo.addAttribute("productos", productos);
 modelo.addAttribute("titulo", "Inventario de Productos");
 return "productos/lista";
 }

 // =========================================================
 // READ - Ver detalle de un producto
 // =========================================================

 /**
 * Muestra el detalle de un producto especifico.
 * Ruta: GET /productos/{id}
 *
 * @param id identificador del producto en la URL
 * @param modelo objeto Model para la vista
 * @param redirectAttrs atributos para mensajes en caso de redireccion
 * @return vista de detalle o redireccion si no existe el producto
 */
 @GetMapping("/{id}")
 public String verDetalle(@PathVariable Long id,
 Model modelo,
 RedirectAttributes redirectAttrs) {
 return productoService.buscarPorId(id)
 .map(producto -> {
 modelo.addAttribute("producto", producto);
 return "productos/detalle";
 })
 .orElseGet(() -> {
 redirectAttrs.addFlashAttribute("error",
 "Producto no encontrado con ID: " + id);
 return "redirect:/productos";
 });
 }

 // =========================================================
 // CREATE - Mostrar formulario de creacion
 // =========================================================

 /**
 * Muestra el formulario vacio para registrar un nuevo producto.
 * Ruta: GET /productos/nuevo
 *
 * @param modelo objeto Model que recibe un Producto vacio como binding
 * @return nombre de la plantilla del formulario
 */
 @GetMapping("/nuevo")
 public String mostrarFormularioCrear(Model modelo) {
 modelo.addAttribute("producto", new Producto());
 modelo.addAttribute("titulo", "Registrar Nuevo Producto");
 modelo.addAttribute("accion", "Guardar");
 return "productos/formulario";
 }

 // =========================================================
 // CREATE - Procesar datos del formulario de creacion
 // =========================================================

 /**
 * Procesa el formulario de creacion y persiste el nuevo producto.
 * Ruta: POST /productos/guardar
 *
 * <p>Si la validacion de bean falla ({@code @Valid}), el formulario
 * se vuelve a mostrar con los errores. Si es exitoso, redirige
 * al listado con un mensaje de confirmacion.</p>
 *
 * @param producto objeto Producto vinculado al formulario HTML
 * @param result resultado de la validacion de Jakarta
 * @param modelo objeto Model en caso de error de validacion
 * @param redirectAttrs atributos flash para mensajes de exito
 * @return redireccion al listado o re-renderizado del formulario
 */
 @PostMapping("/guardar")
 public String guardarProducto(@Valid @ModelAttribute("producto") Producto producto,
 BindingResult result,
 Model modelo,
 RedirectAttributes redirectAttrs) {
 if (result.hasErrors()) {
 modelo.addAttribute("titulo", "Registrar Nuevo Producto");
 modelo.addAttribute("accion", "Guardar");
 return "productos/formulario";
 }
 productoService.guardar(producto);
 redirectAttrs.addFlashAttribute("exito",
 "Producto '" + producto.getNombre() + "' guardado correctamente.");
 return "redirect:/productos";
 }

 // =========================================================
 // UPDATE - Mostrar formulario de edicion
 // =========================================================

 /**
 * Muestra el formulario precargado con los datos del producto a editar.
 * Ruta: GET /productos/editar/{id}
 *
 * @param id identificador del producto a editar
 * @param modelo objeto Model con el producto cargado
 * @param redirectAttrs para redirigir con error si no existe
 * @return plantilla del formulario o redireccion si no se encuentra
 */
 @GetMapping("/editar/{id}")
 public String mostrarFormularioEditar(@PathVariable Long id,
 Model modelo,
 RedirectAttributes redirectAttrs) {
 return productoService.buscarPorId(id)
 .map(producto -> {
 modelo.addAttribute("producto", producto);
 modelo.addAttribute("titulo", "Editar Producto");
 modelo.addAttribute("accion", "Actualizar");
 return "productos/formulario";
 })
 .orElseGet(() -> {
 redirectAttrs.addFlashAttribute("error",
 "Producto no encontrado con ID: " + id);
 return "redirect:/productos";
 });
 }

 // =========================================================
 // UPDATE - Procesar actualizacion
 // =========================================================

 /**
 * Procesa el formulario de edicion y actualiza el producto.
 * Ruta: POST /productos/actualizar/{id}
 *
 * @param id identificador del producto a actualizar
 * @param producto datos nuevos provenientes del formulario
 * @param result resultado de validacion de Jakarta
 * @param modelo modelo para re-renderizado en caso de error
 * @param redirectAttrs atributos flash para mensaje de exito
 * @return redireccion al listado o formulario con errores
 */
 @PostMapping("/actualizar/{id}")
 public String actualizarProducto(@PathVariable Long id,
 @Valid @ModelAttribute("producto") Producto producto,
 BindingResult result,
 Model modelo,
 RedirectAttributes redirectAttrs) {
 if (result.hasErrors()) {
 modelo.addAttribute("titulo", "Editar Producto");
 modelo.addAttribute("accion", "Actualizar");
 return "productos/formulario";
 }
 productoService.actualizar(id, producto);
 redirectAttrs.addFlashAttribute("exito",
 "Producto actualizado correctamente.");
 return "redirect:/productos";
 }

 // =========================================================
 // DELETE - Eliminar un producto
 // =========================================================

 /**
 * Elimina un producto de la base de datos por su ID.
 * Ruta: GET /productos/eliminar/{id}
 *
 * <p>Se usa GET en lugar de DELETE para compatibilidad con
 * los formularios HTML estandar de Thymeleaf (sin JavaScript).</p>
 *
 * @param id identificador del producto a eliminar
 * @param redirectAttrs atributos flash para el mensaje de resultado
 * @return redireccion al listado de productos
 */
 @GetMapping("/eliminar/{id}")
 public String eliminarProducto(@PathVariable Long id,
 RedirectAttributes redirectAttrs) {
 try {
 productoService.eliminar(id);
 redirectAttrs.addFlashAttribute("exito",
 "Producto eliminado correctamente.");
 } catch (RuntimeException e) {
 redirectAttrs.addFlashAttribute("error", e.getMessage());
 }
 return "redirect:/productos";
 }

 // =========================================================
 // BUSQUEDA - Filtrar por nombre
 // =========================================================

 /**
 * Busca productos cuyo nombre contenga el parametro de busqueda.
 * Ruta: GET /productos/buscar?nombre=xxx
 *
 * @param nombre texto a buscar en el nombre del producto
 * @param modelo objeto Model para pasar los resultados a la vista
 * @return plantilla del listado con los resultados filtrados
 */
 @GetMapping("/buscar")
 public String buscarProductos(@RequestParam(value = "nombre",
 defaultValue = "") String nombre,
 Model modelo) {
 List<Producto> productos = productoService.buscarPorNombre(nombre);
 modelo.addAttribute("productos", productos);
 modelo.addAttribute("titulo", "Resultados para: " + nombre);
 modelo.addAttribute("busqueda", nombre);
 return "productos/lista";
 }
}
