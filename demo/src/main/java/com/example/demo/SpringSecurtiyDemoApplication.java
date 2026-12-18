package com.example.demo;

import jakarta.persistence.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class SpringSecurtiyDemoApplication {

	public static void main(String[] args)
	{
		SpringApplication.run(SpringSecurtiyDemoApplication.class, args);


	}














	// Below code is for N+1 query
	@Bean
    CommandLineRunner runDemo(DemoService demoService) {
		return args -> {
			//demoService.seedData();

			System.out.println("\n================ 1. TRIGGERING N+1 PROBLEM ================");
			//demoService.triggerNPlusOne();

			System.out.println("\n================ 2. FIXING WITH @EntityGraph ================");
			//demoService.fixWithEntityGraph();
			System.out.println("=============================================================\n");
		};
	}
}

// -------------------- ENTITIES --------------------

@Entity
class Author {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;

	@OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
	private List<Book> books = new ArrayList<>();

	public Author() {}
	public Author(String name) { this.name = name; }

	public void addBook(Book book) {
		books.add(book);
		book.setAuthor(this);
	}

	public String getName() { return name; }
	public List<Book> getBooks() { return books; }
}

@Entity
class Book {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String title;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "author_id")
	private Author author;

	public Book() {}
	public Book(String title) { this.title = title; }

	public String getTitle() { return title; }
	public void setAuthor(Author author) { this.author = author; }
}

// -------------------- REPOSITORY --------------------

interface AuthorRepository extends JpaRepository<Author, Long> {

	// Fix 1: Using @EntityGraph
	@EntityGraph(attributePaths = {"books"})
	@Query("SELECT a FROM Author a")
	List<Author> findAllWithEntityGraph();

	// Fix 2: Alternative using JOIN FETCH
	@Query("SELECT DISTINCT a FROM Author a JOIN FETCH a.books")
	List<Author> findAllWithJoinFetch();
}

// -------------------- SERVICE --------------------

@Service
class DemoService {
	private final AuthorRepository authorRepository;

	public DemoService(AuthorRepository authorRepository) {
		this.authorRepository = authorRepository;
	}

	@Transactional
	public void seedData() {
		for (int i = 1; i <= 3; i++) {
			Author author = new Author("Author " + i);
			author.addBook(new Book("Book " + i + "A"));
			author.addBook(new Book("Book " + i + "B"));
			authorRepository.save(author);
		}
	}

	@Transactional(readOnly = true)
	public void triggerNPlusOne() {
		// 1 Query: Fetches all 3 authors
		List<Author> authors = authorRepository.findAll();

		// N Queries (3 extra queries): Loops and lazily loads books for each author
		for (Author author : authors) {
			System.out.println(author.getName() + " wrote " + author.getBooks().size() + " books.");
		}
	}

	@Transactional(readOnly = true)
	public void fixWithEntityGraph() {
		// 1 Query total: Fetches authors and books together using LEFT JOIN
		List<Author> authors = authorRepository.findAllWithEntityGraph();

		for (Author author : authors) {
			System.out.println(author.getName() + " wrote " + author.getBooks().size() + " books.");
		}
	}

}
