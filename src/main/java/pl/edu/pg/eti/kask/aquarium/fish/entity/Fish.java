package pl.edu.pg.eti.kask.aquarium.fish.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import pl.edu.pg.eti.kask.aquarium.aquarium.entity.Aquarium;
import pl.edu.pg.eti.kask.aquarium.fish.validation.SpeciesName;
import pl.edu.pg.eti.kask.aquarium.user.entity.User;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

/**
 * Fish (element) living in an aquarium and owned by a user. Owning side of both relations
 * (the foreign keys aquarium_id and user_id are in the fish table).
 * <ul>
 *     <li>optimistic locking: {@code version} is increased by every update; saving a fish read before somebody
 *     else's change fails with OptimisticLockException,</li>
 *     <li>{@code createdAt} and {@code updatedAt} are set automatically before inserting and updating,</li>
 *     <li>Bean Validation annotations check the fields (in forms and before saving to the database),
 *     {@link SpeciesName} is an own validator.</li>
 * </ul>
 */
@Entity
@Table(name = "fish")
public class Fish implements Serializable {

    @Id
    private UUID id;

    @Column(nullable = false)
    @NotBlank(message = "{fish.species.notBlank}")
    @Size(max = 60, message = "{fish.species.size}")
    @SpeciesName
    private String species;

    @Column(name = "length_cm")
    @NotNull(message = "{fish.lengthCm.notNull}")
    @Positive(message = "{fish.lengthCm.positive}")
    private Double lengthCm;

    @Column(name = "purchase_date")
    @NotNull(message = "{fish.purchaseDate.notNull}")
    @PastOrPresent(message = "{fish.purchaseDate.pastOrPresent}")
    private LocalDateTime purchaseDate;

    @NotNull(message = "{fish.quantity.notNull}")
    @Min(value = 1, message = "{fish.quantity.min}")
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "{fish.temperament.notNull}")
    private Temperament temperament;

    @ManyToOne
    @JoinColumn(name = "aquarium_id", nullable = false)
    @NotNull(message = "{fish.aquarium.notNull}")
    private Aquarium aquarium;

    /** Owner of the fish. Optional: fish added in the application do not have an owner yet. */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /** Version for optimistic locking, managed by the persistence provider. */
    @Version
    private Long version;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Fish() {
    }

    /** Called by the persistence provider before the fish is inserted. */
    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        updatedAt = createdAt;
    }

    /** Called by the persistence provider before changes of the fish are updated in the database. */
    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public Fish(UUID id, String species, Double lengthCm, LocalDateTime purchaseDate, Integer quantity,
                Temperament temperament, Aquarium aquarium, User user) {
        this.id = id;
        this.species = species;
        this.lengthCm = lengthCm;
        this.purchaseDate = purchaseDate;
        this.quantity = quantity;
        this.temperament = temperament;
        this.aquarium = aquarium;
        this.user = user;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }

    public Double getLengthCm() { return lengthCm; }
    public void setLengthCm(Double lengthCm) { this.lengthCm = lengthCm; }

    public LocalDateTime getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDateTime purchaseDate) { this.purchaseDate = purchaseDate; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Temperament getTemperament() { return temperament; }
    public void setTemperament(Temperament temperament) { this.temperament = temperament; }

    public Aquarium getAquarium() { return aquarium; }
    public void setAquarium(Aquarium aquarium) { this.aquarium = aquarium; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Fish that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return "Fish{id=" + id + ", species='" + species + "', lengthCm=" + lengthCm
                + ", purchaseDate=" + purchaseDate + ", quantity=" + quantity + ", temperament=" + temperament
                + ", aquarium=" + (aquarium != null ? aquarium.getName() : null)
                + ", user=" + (user != null ? user.getLogin() : null) + "}";
    }
}
