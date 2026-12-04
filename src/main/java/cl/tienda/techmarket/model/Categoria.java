package cl.tienda.techmarket.model;

/**
 * Categorías permitidas para un producto.
 *
 * Equivale al tipo literal Categoria del frontend: al ser un enum,
 * la base de datos y la API solo aceptan estos cuatro valores.
 */
public enum Categoria {
    NOTEBOOKS,
    SMARTPHONES,
    GAMING,
    ACCESORIOS
}
