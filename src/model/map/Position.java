package model.map;

// Posizione di una cella: x = colonna, y = riga.
// Il record genera da solo costruttore, x(), y(), equals, hashCode e toString
public record Position(int x, int y) {
}
