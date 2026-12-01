package pl.edu.pg.eti.kask.aquarium.user.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import pl.edu.pg.eti.kask.aquarium.user.entity.User;
import pl.edu.pg.eti.kask.aquarium.user.entity.User_;
import pl.edu.pg.eti.kask.aquarium.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA based user repository. Request scoped, like the container managed EntityManager it uses.
 */
@RequestScoped
public class UserRepository implements Repository<User, UUID> {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<User> find(UUID id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    @Override
    public List<User> findAll() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<User> query = cb.createQuery(User.class);
        Root<User> user = query.from(User.class);
        query.select(user).orderBy(cb.asc(user.get(User_.login)));
        return em.createQuery(query).getResultList();
    }

    public Optional<User> findByLogin(String login) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<User> query = cb.createQuery(User.class);
        Root<User> user = query.from(User.class);
        query.select(user).where(cb.equal(user.get(User_.login), login));
        return em.createQuery(query)
                .getResultStream()
                .findFirst();
    }

    @Override
    public void create(User entity) {
        em.persist(entity);
    }

    @Override
    public void update(User entity) {
        em.merge(entity);
    }

    @Override
    public void delete(User entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
