
package utb.fai.soapservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;
import utb.fai.soapservice.Repository.AuthorRepository;
import utb.fai.soapservice.Repository.BookRepository;

@Service
@Transactional
public class LibraryService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public LibraryService(
            BookRepository bookRepository,
            AuthorRepository authorRepository) {

        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public AuthorPersistent getAuthor(long authorId) {
        return authorRepository.findById(authorId)
            .orElseThrow(() ->
                error("Author not found: " + authorId));
    }

    public BookPersistent getBook(long bookId) {
        return bookRepository.findById(bookId)
            .orElseThrow(() ->
                error("Book not found: " + bookId));
    }

    public AuthorPersistent createAuthor(
            AuthorPersistent author) {

        if (author == null ||
            !validName(author.getName()) ||
            !validName(author.getSurname())) {

            throw error("Invalid author name or surname");
        }

        author.setId(null);

        return authorRepository.save(author);
    }

    public void deleteAuthor(long authorId) {

        AuthorPersistent author = getAuthor(authorId);

        bookRepository.deleteByAuthor_Id(authorId);
        bookRepository.flush();

        authorRepository.delete(author);
    }

    public BookPersistent createBook(BookPersistent book) {

        validateBook(book);

        book.setId(null);
        book.setAuthor(getAuthor(book.getAuthor().getId()));

        return bookRepository.save(book);
    }

    public BookPersistent updateBook(
            long bookId, BookPersistent book) {

        BookPersistent existing = getBook(bookId);

        validateBook(book);

        existing.setTitle(book.getTitle());
        existing.setAuthor(
            getAuthor(book.getAuthor().getId()));

        return bookRepository.save(existing);
    }

    public void deleteBook(long bookId) {
        bookRepository.delete(getBook(bookId));
    }

    private boolean validName(String name) {
        return name != null &&
               name.matches("[\\p{L}]+");
    }

    private void validateBook(BookPersistent book) {

        if (book == null) {
            throw error("Missing book");
        }

        if (book.getTitle() == null ||
            book.getTitle().isBlank()) {

            throw error("Invalid book title");
        }

        if (book.getAuthor() == null ||
            book.getAuthor().getId() == null) {

            throw error("Invalid author ID");
        }

        getAuthor(book.getAuthor().getId());
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(
            "ERROR: " + message);
    }
}
