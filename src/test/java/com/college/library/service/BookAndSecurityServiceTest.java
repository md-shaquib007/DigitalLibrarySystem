package com.college.library.service;

import com.college.library.dto.BookDto;
import com.college.library.entity.Book;
import com.college.library.entity.BorrowRecord;
import com.college.library.entity.BorrowStatus;
import com.college.library.entity.User;
import com.college.library.exception.LibraryException;
import com.college.library.exception.ValidationException;
import com.college.library.repository.BorrowRepository;
import com.college.library.util.FileUploadUtil;
import com.college.library.util.ValidationUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookAndSecurityServiceTest {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    @DisplayName("FileUploadUtil validates %PDF- magic bytes and rejects path traversal")
    void testFileUploadPdfHeaderAndTraversal(@TempDir Path tempDir) throws Exception {
        byte[] fakePdf = "<html><script>alert(1)</script></html>".getBytes(StandardCharsets.UTF_8);
        LibraryException sigEx = assertThrows(LibraryException.class,
                () -> FileUploadUtil.saveBookFile(fakePdf, "notes.pdf", tempDir.toString()));
        assertTrue(sigEx.getMessage().contains("PDF"));

        byte[] validPdf = "%PDF-1.4\n%Valid sample PDF content".getBytes(StandardCharsets.UTF_8);
        String relPath = FileUploadUtil.saveBookFile(validPdf, "syllabus.pdf", tempDir.toString());
        assertTrue(relPath.endsWith(".pdf"));
        assertTrue(Files.exists(FileUploadUtil.resolveFilePath(relPath, tempDir.toString())));

        assertThrows(LibraryException.class,
                () -> FileUploadUtil.deleteFile("../../outside.pdf", tempDir.toString()));
    }

    @Test
    @DisplayName("BookDto rejects non-positive totalCopies")
    void testBookDtoTotalCopiesValidation() {
        BookDto dto = new BookDto();
        dto.setTitle("Clean Architecture");
        dto.setCategoryId(1L);
        dto.setTotalCopies(0);

        assertThrows(ValidationException.class, () -> ValidationUtil.validate(dto));
    }

    @Test
    @DisplayName("BorrowService forbids non-staff member from returning another member's book")
    void testBorrowReturnOwnershipCheck() throws Exception {
        BorrowRepository borrowRepo = mock(BorrowRepository.class);
        BorrowService service = new BorrowService();
        setField(service, "borrowRepository", borrowRepo);

        User borrower = new User();
        borrower.setId(42L);
        Book book = new Book();
        book.setId(7L);

        BorrowRecord rec = new BorrowRecord();
        rec.setId(15L);
        rec.setUser(borrower);
        rec.setBook(book);
        rec.setStatus(BorrowStatus.BORROWED);

        when(borrowRepo.findById(15L)).thenReturn(Optional.of(rec));

        assertThrows(ValidationException.class,
                () -> service.returnBook(15L, 99L, false));
    }

    @Test
    @DisplayName("IsbnLookupService cleans dashes cleanly and handles blank ISBN")
    void testIsbnLookupBlank() {
        IsbnLookupService lookup = new IsbnLookupService();
        assertTrue(lookup.lookupByIsbn("").isEmpty());
        assertTrue(lookup.lookupByIsbn("---").isEmpty());
    }
}
