
package utb.fai.soapservice;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;

import com.example.book_web_service.*;

@Endpoint
public class LibraryEndpoint {

    private static final String NAMESPACE_URI =
        "http://example.com/book-web-service";

    private final LibraryService libraryService;

    public LibraryEndpoint(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    // GET AUTHOR

    @PayloadRoot(namespace = NAMESPACE_URI,
                 localPart = "getAuthorRequest")
    @ResponsePayload
    public GetAuthorResponse getAuthor(
            @RequestPayload GetAuthorRequest request) {

        GetAuthorResponse response =
            new GetAuthorResponse();

        response.setAuthor(toSoap(
            libraryService.getAuthor(request.getAuthorId())));

        return response;
    }

    // CREATE AUTHOR

    @PayloadRoot(namespace = NAMESPACE_URI,
                 localPart = "createAuthorRequest")
    @ResponsePayload
    public CreateAuthorResponse createAuthor(
            @RequestPayload CreateAuthorRequest request) {

        CreateAuthorResponse response =
            new CreateAuthorResponse();

        response.setAuthor(toSoap(
            libraryService.createAuthor(
                toPersistent(request.getAuthor()))));

        return response;
    }

    // DELETE AUTHOR

    @PayloadRoot(namespace = NAMESPACE_URI,
                 localPart = "deleteAuthorRequest")
    @ResponsePayload
    public DeleteAuthorResponse deleteAuthor(
            @RequestPayload DeleteAuthorRequest request) {

        libraryService.deleteAuthor(request.getAuthorId());

        DeleteAuthorResponse response =
            new DeleteAuthorResponse();

        response.setMessage("Author deleted successfully");

        return response;
    }

    // GET BOOK

    @PayloadRoot(namespace = NAMESPACE_URI,
                 localPart = "getBookRequest")
    @ResponsePayload
    public GetBookResponse getBook(
            @RequestPayload GetBookRequest request) {

        GetBookResponse response =
            new GetBookResponse();

        response.setBook(toSoap(
            libraryService.getBook(request.getBookId())));

        return response;
    }

    // CREATE BOOK

    @PayloadRoot(namespace = NAMESPACE_URI,
                 localPart = "createBookRequest")
    @ResponsePayload
    public CreateBookResponse createBook(
            @RequestPayload CreateBookRequest request) {

        CreateBookResponse response =
            new CreateBookResponse();

        response.setBook(toSoap(
            libraryService.createBook(
                toPersistent(request.getBook()))));

        return response;
    }

    // UPDATE BOOK

    @PayloadRoot(namespace = NAMESPACE_URI,
                 localPart = "updateBookRequest")
    @ResponsePayload
    public UpdateBookResponse updateBook(
            @RequestPayload UpdateBookRequest request) {

        UpdateBookResponse response =
            new UpdateBookResponse();

        response.setBook(toSoap(
            libraryService.updateBook(
                request.getBookId(),
                toPersistent(request.getBook()))));

        return response;
    }

    // DELETE BOOK

    @PayloadRoot(namespace = NAMESPACE_URI,
                 localPart = "deleteBookRequest")
    @ResponsePayload
    public DeleteBookResponse deleteBook(
            @RequestPayload DeleteBookRequest request) {

        libraryService.deleteBook(request.getBookId());

        DeleteBookResponse response =
            new DeleteBookResponse();

        response.setMessage("Book deleted successfully");

        return response;
    }

    // CONVERSION METHODS

    private Author toSoap(AuthorPersistent persistent) {

        Author author = new Author();

        author.setId(persistent.getId());
        author.setName(persistent.getName());
        author.setSurname(persistent.getSurname());

        return author;
    }

    private Book toSoap(BookPersistent persistent) {

        Book book = new Book();

        book.setId(persistent.getId());
        book.setTitle(persistent.getTitle());
        book.setAuthorID(persistent.getAuthor().getId());

        return book;
    }

    private AuthorPersistent toPersistent(Author author) {

        AuthorPersistent persistent =
            new AuthorPersistent();

        persistent.setId(author.getId());
        persistent.setName(author.getName());
        persistent.setSurname(author.getSurname());

        return persistent;
    }

    private BookPersistent toPersistent(Book book) {

        BookPersistent persistent =
            new BookPersistent();

        persistent.setId(book.getId());
        persistent.setTitle(book.getTitle());

        AuthorPersistent author = new AuthorPersistent();
        author.setId(book.getAuthorID());

        persistent.setAuthor(author);

        return persistent;
    }
}
