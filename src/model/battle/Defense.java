package model.battle;

// Qualcosa che difende un esercito in battaglia (es. un edificio difensivo).
public interface Defense {

	// Danno alle truppe di terra
	int getGroundDamage();

	// Danno alle truppe volanti
	int getAirDamage();
}
