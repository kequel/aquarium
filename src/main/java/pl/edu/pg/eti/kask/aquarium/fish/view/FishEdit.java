package pl.edu.pg.eti.kask.aquarium.fish.view;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pl.edu.pg.eti.kask.aquarium.aquarium.entity.Aquarium;
import pl.edu.pg.eti.kask.aquarium.aquarium.service.AquariumService;
import pl.edu.pg.eti.kask.aquarium.fish.entity.Fish;
import pl.edu.pg.eti.kask.aquarium.fish.entity.Temperament;
import pl.edu.pg.eti.kask.aquarium.exception.AccessDeniedException;
import pl.edu.pg.eti.kask.aquarium.exception.VersionConflictException;
import pl.edu.pg.eti.kask.aquarium.fish.service.FishService;
import pl.edu.pg.eti.kask.aquarium.view.HttpErrors;

import java.io.Serializable;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

/**
 * Backing bean of the "edit fish" form (fish/edit.xhtml?id=...). View scoped: the fish being edited is kept
 * between displaying the form and submitting it.
 */
@ViewScoped
@Named
public class FishEdit implements Serializable {

    private final FishService fishService;
    private final AquariumService aquariumService;

    /** Fish identifier, set from the {@code id} request parameter. */
    private UUID id;

    private Fish fish;

    /** Current state from the database, read after a failed save because of a version conflict. */
    private Fish current;

    private List<Aquarium> aquariums;

    @Inject
    public FishEdit(FishService fishService, AquariumService aquariumService) {
        this.fishService = fishService;
        this.aquariumService = aquariumService;
    }

    /** Required by CDI to create a proxy of a normal scoped bean. */
    protected FishEdit() {
        this(null, null);
    }

    /**
     * Loads the fish to edit. Called once, when the form is opened.
     */
    public void init() {
        try {
            fish = id == null ? null : fishService.find(id).orElse(null);
        } catch (AccessDeniedException ex) {
            // Direct link to somebody else's fish: only the owner and an administrator may open it.
            HttpErrors.forbidden();
            return;
        }
        if (fish == null) {
            HttpErrors.notFound();
        }
    }

    /**
     * Saves the changes and shows the fish's aquarium (redirect after POST).
     * If somebody else changed the fish in the meantime (optimistic locking), nothing is saved: the user gets
     * a message, the current state from the database is shown next to the form and the form keeps the values
     * entered by the user. Saving again overwrites the current state (the form takes over its version).
     */
    public String save() {
        try {
            fishService.update(fish);
        } catch (VersionConflictException ex) {
            current = fishService.find(id).orElse(null);
            if (current == null) {
                HttpErrors.notFound();
                return null;
            }
            fish.setVersion(current.getVersion());
            FacesContext context = FacesContext.getCurrentInstance();
            ResourceBundle messages = context.getApplication().getResourceBundle(context, "msg");
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    messages.getString("fish.conflict.message"), null));
            return null;
        }
        return "/aquarium/view?faces-redirect=true&id=" + fish.getAquarium().getId();
    }

    /** @return the state from the database after a version conflict, null if there was no conflict */
    public Fish getCurrent() { return current; }

    /** Options of the aquarium drop-down list. */
    public List<Aquarium> getAquariums() {
        if (aquariums == null) {
            aquariums = aquariumService.findAll();
        }
        return aquariums;
    }

    /** Options of the temperament drop-down list. */
    public Temperament[] getTemperaments() {
        return Temperament.values();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Fish getFish() { return fish; }
}
