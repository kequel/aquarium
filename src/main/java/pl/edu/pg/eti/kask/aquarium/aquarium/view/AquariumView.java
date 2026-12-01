package pl.edu.pg.eti.kask.aquarium.aquarium.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pl.edu.pg.eti.kask.aquarium.aquarium.entity.Aquarium;
import pl.edu.pg.eti.kask.aquarium.aquarium.service.AquariumService;
import pl.edu.pg.eti.kask.aquarium.fish.entity.Fish;
import pl.edu.pg.eti.kask.aquarium.fish.entity.Temperament;
import pl.edu.pg.eti.kask.aquarium.fish.filter.FishFilter;
import pl.edu.pg.eti.kask.aquarium.fish.service.FishService;
import pl.edu.pg.eti.kask.aquarium.view.HttpErrors;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * Backing bean of the aquarium details view (aquarium/view.xhtml?id=...). View scoped: the aquarium and its fish
 * are kept while the user stays on the page, so a "delete" button in the table knows which fish was clicked.
 */
@ViewScoped
@Named
public class AquariumView implements Serializable {

    private final AquariumService aquariumService;
    private final FishService fishService;

    /** Aquarium identifier, set from the {@code id} request parameter. */
    private UUID id;

    private Aquarium aquarium;

    private List<Fish> fish;

    /** Values of the filter form, kept while the user stays on the page. */
    private FishFilter filter = new FishFilter();

    @Inject
    public AquariumView(AquariumService aquariumService, FishService fishService) {
        this.aquariumService = aquariumService;
        this.fishService = fishService;
    }

    /** Required by CDI to create a proxy of a normal scoped bean. */
    protected AquariumView() {
        this(null, null);
    }

    /**
     * Loads the aquarium and the fish the caller may see: an administrator all of them (straight from
     * the aquarium), a user only own ones (see FishService.findAllByAquarium).
     * Called once, when the page is opened.
     */
    public void init() {
        aquarium = id == null ? null : aquariumService.find(id).orElse(null);
        if (aquarium == null) {
            HttpErrors.notFound();
            return;
        }
        loadFish();
    }

    /**
     * Deletes a fish and reloads the list. Called with AJAX, only the fish table is rendered again.
     */
    public void deleteFish(Fish toDelete) {
        fishService.delete(toDelete.getId());
        loadFish();
    }

    /** Shows only fish matching the filter (AJAX, only the list is rendered again). */
    public void applyFilter() {
        loadFish();
    }

    /** Clears the filter and shows all fish again. */
    public void clearFilter() {
        filter = new FishFilter();
        loadFish();
    }

    private void loadFish() {
        fish = fishService.findAllByAquarium(id, filter).orElseThrow();
    }

    public FishFilter getFilter() { return filter; }

    /** Options of the temperament drop-down list in the filter. */
    public Temperament[] getTemperaments() {
        return Temperament.values();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Aquarium getAquarium() { return aquarium; }

    public List<Fish> getFish() { return fish; }
}
