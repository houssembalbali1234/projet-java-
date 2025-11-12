package model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleStringProperty;

public class Voiture {
    private final IntegerProperty id;
    private final StringProperty marque;
    private final StringProperty modele;
    private final IntegerProperty annee;

    public Voiture(int id, String marque, String modele, int annee) {
        this.id = new SimpleIntegerProperty(id);
        this.marque = new SimpleStringProperty(marque);
        this.modele = new SimpleStringProperty(modele);
        this.annee = new SimpleIntegerProperty(annee);
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public StringProperty marqueProperty() {
        return marque;
    }

    public StringProperty modeleProperty() {
        return modele;
    }

    public IntegerProperty anneeProperty() {
        return annee;
    }

    public int getId() {
        return id.get();
    }

    public String getMarque() {
        return marque.get();
    }

    public String getModele() {
        return modele.get();
    }

    public int getAnnee() {
        return annee.get();
    }
}
