package isi.diti3.book_management_javafx.repositories;

import isi.diti3.book_management_javafx.config.JpaUtil;
import isi.diti3.book_management_javafx.entities.Category;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class CategoryRepository {

    private EntityManager em = JpaUtil.getEntityManager();

    public List<Category> findAll() {
            return em.createQuery(
                    "FROM Category c ORDER BY c.id", Category.class)
                    .getResultList();
    }

    public List<Category> findAllActive() {
            return em.createQuery(
                    "FROM Category c WHERE c.state = true ORDER BY c.name", Category.class)
                    .getResultList();
    }

    public Optional<Category> findById(int id) {
            return Optional.ofNullable(em.find(Category.class, id));
    }

    public Category save(Category category) {
            em.getTransaction().begin();
            Category result;
            if (category.getId() == 0) {
                em.persist(category);
                result = category;
            } else {
                result = em.merge(category);
            }
            em.getTransaction().commit();
            return result;
    }

    public boolean delete(int id) {
            em.getTransaction().begin();
            Category category = em.find(Category.class, id);
            if (category == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(category);
            em.getTransaction().commit();
            return true;
    }
}
