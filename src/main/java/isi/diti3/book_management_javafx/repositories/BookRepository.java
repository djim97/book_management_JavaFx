package isi.diti3.book_management_javafx.repositories;

import isi.diti3.book_management_javafx.config.JpaUtil;
import isi.diti3.book_management_javafx.entities.Book;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class BookRepository {

    private EntityManager em = JpaUtil.getEntityManager();

    public List<Book> findAll() {
            return em.createQuery(
                    "SELECT b FROM Book b LEFT JOIN FETCH b.category ORDER BY b.id", Book.class)
                    .getResultList();
    }

    public List<Book> search(String query) {
        String pattern = "%" + query.toLowerCase() + "%";
            return em.createQuery("""
                    SELECT b FROM Book b LEFT JOIN FETCH b.category
                    WHERE LOWER(b.title)  LIKE :q
                       OR LOWER(b.author) LIKE :q
                       OR LOWER(b.isbn)   LIKE :q
                    ORDER BY b.title
                    """, Book.class)
                    .setParameter("q", pattern)
                    .getResultList();
    }

    public Optional<Book> findById(int id) {
            return Optional.ofNullable(em.find(Book.class, id));
    }

    public Book save(Book book) {
            em.getTransaction().begin();
            Book result;
            if (book.getId() == 0) {
                em.persist(book);
                result = book;
            } else {
                result = em.merge(book);
            }
            em.getTransaction().commit();
            return result;
    }

    public boolean delete(int id) {
            em.getTransaction().begin();
            Book book = em.find(Book.class, id);
            if (book == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(book);
            em.getTransaction().commit();
            return true;
    }
}
