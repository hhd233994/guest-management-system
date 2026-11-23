package com.example.demo.service;

import com.example.demo.Book;
import com.example.demo.BookMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookMapper bookMapper;

    public BookService(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    public List<Book> findAll() {
        return bookMapper.findAll();
    }

    public List<Book> findByAuthor(String author) {
      return bookMapper.findByAuthor(author);
    }

    public String addBook(Book book) {
        bookMapper.insert(book);
        return "收到图书：" + book.getTitle();
    }

    public boolean update(int id, Book book) {
        book.setId(id);
        int rows = bookMapper.update(book);
    if(rows >  0){
        return true;
    }
        return false;

    }

    public boolean delete(int id) {
        int rows = bookMapper.deleteById(id);

       if(rows > 0 ){
        return true;
       }
        return  false;
    }
}
