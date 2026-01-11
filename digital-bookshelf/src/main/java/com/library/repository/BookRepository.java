package com.library.repository;

import com.library.model.Book;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class BookRepository {

    private final List<Book> db = Collections.synchronizedList(new ArrayList<>());

    public Book save(Book book) {
        db.add(book); // atomic add, no sync block needed
        return book;
    }

    public List<Book> findAll() {
        // FIX 1: Must lock the list manually when creating a copy or iterating!
        synchronized (db) {
            return new ArrayList<>(db);
        }
    }

    public Optional<Book> findById(String id) {
        // FIX 2: Streams iterate over the list, so we MUST lock it.
        synchronized (db) {
            return db.stream()
                    .filter(b -> b.getId().equals(id))
                    .findFirst();
        }
    }

    public boolean deleteById(String id) {
        // removeIf is internally synchronized, so this is safe as-is.
        return db.removeIf(b -> b.getId().equals(id));
    }
}