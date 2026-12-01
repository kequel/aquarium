package pl.edu.pg.eti.kask.aquarium.fish.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import pl.edu.pg.eti.kask.aquarium.aquarium.entity.Aquarium;
import pl.edu.pg.eti.kask.aquarium.fish.entity.Fish;
import pl.edu.pg.eti.kask.aquarium.fish.entity.Fish_;
import pl.edu.pg.eti.kask.aquarium.fish.filter.FishFilter;
import pl.edu.pg.eti.kask.aquarium.user.entity.User_;
import pl.edu.pg.eti.kask.aquarium.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequestScoped
public class FishRepository implements Repository<Fish, UUID> {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Fish> find(UUID id) {
        return Optional.ofNullable(em.find(Fish.class, id));
    }

    @Override
    public List<Fish> findAll() {
        return findAll(null, null, new FishFilter());
    }

    /** Fish of one user, filtered by the database. */
    public List<Fish> findAllByUser(String login) {
        return findAll(null, login, new FishFilter());
    }

    /**
     * Builds the query dynamically with Criteria API: only the conditions that were given are added,
     * all of them joined with AND. Without any condition all fish are returned.
     *
     * @param aquarium only fish of this aquarium, null for all aquariums
     * @param owner    only fish of this user (login), null for all users
     * @param filter   values from the filter form, empty ones are ignored
     */
    public List<Fish> findAll(Aquarium aquarium, String owner, FishFilter filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Fish> query = cb.createQuery(Fish.class);
        Root<Fish> fish = query.from(Fish.class);

        List<Predicate> conditions = new ArrayList<>();
        if (aquarium != null) {
            conditions.add(cb.equal(fish.get(Fish_.aquarium), aquarium));
        }
        if (owner != null) {
            conditions.add(cb.equal(fish.get(Fish_.user).get(User_.login), owner));
        }
        if (!FishFilter.isBlank(filter.getSpecies())) {
            conditions.add(cb.like(cb.lower(fish.get(Fish_.species)),
                    "%" + filter.getSpecies().strip().toLowerCase() + "%"));
        }
        if (filter.getLengthCm() != null) {
            conditions.add(cb.equal(fish.get(Fish_.lengthCm), filter.getLengthCm()));
        }
        if (filter.getPurchaseDate() != null) {
            // The whole day: from midnight (inclusive) to the next midnight (exclusive).
            conditions.add(cb.greaterThanOrEqualTo(fish.get(Fish_.purchaseDate),
                    filter.getPurchaseDate().atStartOfDay()));
            conditions.add(cb.lessThan(fish.get(Fish_.purchaseDate),
                    filter.getPurchaseDate().plusDays(1).atStartOfDay()));
        }
        if (filter.getQuantity() != null) {
            conditions.add(cb.equal(fish.get(Fish_.quantity), filter.getQuantity()));
        }
        if (filter.getTemperament() != null) {
            conditions.add(cb.equal(fish.get(Fish_.temperament), filter.getTemperament()));
        }
        if (!FishFilter.isBlank(filter.getOwner())) {
            conditions.add(cb.equal(fish.get(Fish_.user).get(User_.login), filter.getOwner().strip()));
        }

        query.select(fish)
                .where(cb.and(conditions.toArray(new Predicate[0])))
                .orderBy(cb.asc(fish.get(Fish_.species)));
        return em.createQuery(query).getResultList();
    }

    @Override
    public void create(Fish entity) {
        em.persist(entity);
    }

    @Override
    public void update(Fish entity) {
        em.merge(entity);
        // Send the update now, so a version conflict (OptimisticLockException) is reported here,
        // not later at the end of the transaction.
        em.flush();
    }

    @Override
    public void delete(Fish entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
