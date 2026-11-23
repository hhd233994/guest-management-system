package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Book;
import com.example.demo.service.BookService;

@RestController 
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;

        }
    @PostMapping("/books")
     public String addBook(@RequestBody Book book){
        return bookService.addBook(book);
    }

    @GetMapping("/books")
    public List<Book> getBooks() {
        return bookService.findAll();
    }

    @GetMapping("/books/search")
    public List<Book> searchBooks(@RequestParam  String author){
        return bookService.findByAuthor(author);
}

    @PutMapping("/books/{id}")
    public String updateBook(@PathVariable int id, @RequestBody Book updateBook){
    boolean ok = bookService.update(id, updateBook);

    if(ok){
        return "更新成功";
    }
        return "没有找到图书";
    }

    @DeleteMapping ("/books/{id}")
    public String deleteBook(@PathVariable int id){
       boolean ok = bookService.delete(id);

       if(ok){
        return "删除成功";
       }
        return  "没有找到图书";
    }

}
