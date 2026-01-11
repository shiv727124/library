package com.library.controller;

import com.library.dto.BookRequest;
import com.library.model.Book;
import com.library.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/v1/books") // Versioning [cite: 55]
@RequiredArgsConstructor
@Tag(name = "Library API", description = "Management endpoints") // Swagger
public class BookController {

    private final BookService bookService;

    // --- 1. POST (Async) - LIBRARIAN ONLY [cite: 101, 112] ---
    @PostMapping
    @Operation(summary = "Add a new book", description = "Starts async processing. Returns 202 Accepted.") // [cite: 152]
    public ResponseEntity<EntityModel<Book>> addBook(@Valid @RequestBody BookRequest request) {
        Book savedBook = bookService.addBookAsync(request);

        // Return 202 Accepted
        return ResponseEntity.accepted().body(addLinks(savedBook));
    }

    // --- 2. GET (Filter, Sort, Paginate) - PUBLIC [cite: 41, 102] ---
    @GetMapping
    @Operation(summary = "Get all books", description = "Supports filtering by author and sorting")
    public ResponseEntity<List<Book>> getAllBooks(
            @RequestParam(required = false) String author,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(bookService.searchBooks(author, sort, page, size));
    }

    // --- 3. GET ONE (HATEOAS) [cite: 45] ---
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Book>> getBookById(@PathVariable String id) {
        return bookService.findById(id)
                .map(book -> ResponseEntity.ok(addLinks(book)))
                .orElse(ResponseEntity.notFound().build());
    }

    // --- 4. PUT (Update) [cite: 23] ---
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Book>> updateBook(@PathVariable String id, @Valid @RequestBody BookRequest request) {
        return bookService.updateBook(id, request)
                .map(book -> ResponseEntity.ok(addLinks(book)))
                .orElse(ResponseEntity.notFound().build());
    }

    // --- 5. DELETE - ADMIN ONLY [cite: 29, 56] ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable String id) {
        if (bookService.deleteBook(id)) {
            return ResponseEntity.noContent().build(); // 204 No Content
        }
        return ResponseEntity.notFound().build();
    }

    // --- 6. ANALYTICS - AUDIT [cite: 132] ---
    @GetMapping("/analytics/audit")
    public ResponseEntity<Map<String, Long>> getAudit() {
        return ResponseEntity.ok(bookService.getInventoryAudit());
    }

    // Helper: Add HATEOAS Links [cite: 48, 52]
    private EntityModel<Book> addLinks(Book book) {
        EntityModel<Book> model = EntityModel.of(book);
        model.add(linkTo(methodOn(BookController.class).getBookById(book.getId())).withSelfRel()); // [cite: 50]
        model.add(linkTo(methodOn(BookController.class).getAllBooks(null, "asc", 0, 10)).withRel("all-books")); // [cite: 51]
        return model;
    }
}