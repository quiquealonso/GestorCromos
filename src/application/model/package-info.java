/**
 * Model classes for GestorCromos application.
 *
 * This package contains the domain entities used across the application and UI:
 * - Cromo: representation of a collectible card (player data, images, stats).
 * - Equipo: team metadata and assets.
 * - Coleccion: grouping of cromos by year.
 * - Estadistica: per-cromo performance data.
 * - TipoCarta: enumeration of card types.
 *
 * Javadoc guidance:
 * - Keep model classes documented with a clear description of each field's semantics
 *   and the intended visibility (public API vs internal use).
 * - Document any invariants (for example, non-null fields) and methods that change
 *   the model state (setters) using @param and @throws tags where relevant.
 *
 * @since 1.0
 */
package application.model;