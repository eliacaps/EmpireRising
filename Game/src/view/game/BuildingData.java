package view.game;

// Classe pensata per contenere esclusivamente i dati degli edifici del villaggio
public record BuildingData(String name, int col, int row, int size, int level) {

}

/*Questa riga equivale a una classe con:
- cinque campi private final;
- un costruttore con i cinque parametri;
- i metodi di lettura name(), col(), row(), size(), level();
- equals, hashCode e toString già scritti. */
