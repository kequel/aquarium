package pl.edu.pg.eti.kask.aquarium.fish.filter;

import pl.edu.pg.eti.kask.aquarium.fish.entity.Temperament;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Values entered in the fish filter form. Every value is optional, an empty one is ignored; all given values
 * must be met at the same time (AND). Turned into a database query by FishRepository.
 */
public class FishFilter implements Serializable {

    /** Part of the species name, case is ignored. */
    private String species;

    private Double lengthCm;

    /** Day of the purchase (the time is ignored). */
    private LocalDate purchaseDate;

    private Integer quantity;

    private Temperament temperament;

    /** Login of the owner. */
    private String owner;

    public boolean isEmpty() {
        return isBlank(species) && lengthCm == null && purchaseDate == null && quantity == null
                && temperament == null && isBlank(owner);
    }

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }

    public Double getLengthCm() { return lengthCm; }
    public void setLengthCm(Double lengthCm) { this.lengthCm = lengthCm; }

    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Temperament getTemperament() { return temperament; }
    public void setTemperament(Temperament temperament) { this.temperament = temperament; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
}
