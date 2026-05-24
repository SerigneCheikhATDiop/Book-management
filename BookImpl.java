package services.impl;

import config.ConnexionDB;
import entities.Book;
import entities.Category;
import services.IBook;

import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookImpl implements IBook {

    private ConnexionDB db = new ConnexionDB();
    private ResultSet rs;
    private int ok;

    // CREATE — Insérer un nouveau livre dans la table book

    @Override
    public int create(Book book) {
        String sql = "INSERT INTO book (title, author, isbn, count_pages, publication_year, category_id, created_at, updated_at) "
                   + "VALUES (?,?,?,?,?,?,?,?)";
        try {
            // 1. Connexion + préparation de la requête
            db.initPrepar(sql);

            // 2. Remplacement des ? par les vraies valeurs
            db.getPstm().setString(1, book.getTitle());
            db.getPstm().setString(2, book.getAuthor());
            db.getPstm().setString(3, book.getIsbn());
            db.getPstm().setInt(4, book.getCountPages());
            db.getPstm().setInt(5, book.getPublicationYear());
            db.getPstm().setInt(6, book.getCategory().getId()); // clé étrangère → on prend l'id de la Category
            db.getPstm().setObject(7, LocalDateTime.now());     // created_at = maintenant
            db.getPstm().setObject(8, null);                    // updated_at = null au départ

            // 3. Exécution de l'INSERT
            ok = db.executeMaj();
            db.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return ok; // retourne 1 si succès, 0 si échec
    }

    // UPDATE — Modifier un livre existant par son id

    @Override
    public int update(Book book) {
        String sql = "UPDATE book SET title=?, author=?, isbn=?, count_pages=?, publication_year=?, category_id=?, updated_at=? "
                   + "WHERE id=?";
        try {
            db.initPrepar(sql);

            db.getPstm().setString(1, book.getTitle());
            db.getPstm().setString(2, book.getAuthor());
            db.getPstm().setString(3, book.getIsbn());
            db.getPstm().setInt(4, book.getCountPages());
            db.getPstm().setInt(5, book.getPublicationYear());
            db.getPstm().setInt(6, book.getCategory().getId());
            db.getPstm().setObject(7, LocalDateTime.now()); // updated_at = maintenant
            db.getPstm().setInt(8, book.getId());           // WHERE id = ?

            ok = db.executeMaj();
            db.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return ok;
    }

    // DELETE — Supprimer un livre par son id

    @Override
    public int delete(int id) {
        String sql = "DELETE FROM book WHERE id=?";
        try {
            db.initPrepar(sql);

            db.getPstm().setInt(1, id); // on passe uniquement l'id

            ok = db.executeMaj();
            db.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return ok;
    }

    // GET ALL — Récupérer tous les livres (avec leur catégorie)

    @Override
    public List<Book> getAll() {
        String sql = "SELECT b.id, b.title, b.author, b.isbn, b.count_pages, b.publication_year, "
                   + "b.created_at, b.updated_at, "
                   + "c.id AS cat_id, c.name AS cat_name, c.state AS cat_state "
                   + "FROM book b "
                   + "LEFT JOIN category c ON b.category_id = c.id "
                   + "ORDER BY b.title ASC";

        List<Book> books = new ArrayList<>();
        try {
            db.initPrepar(sql);
            rs = db.executeSelect();

            // On parcourt chaque ligne retournée par la BD
            while (rs.next()) {
                books.add(mapRow(rs)); // on transforme la ligne en objet Book
            }
            db.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return books;
    }

    // GET — Récupérer un seul livre par son id

    @Override
    public Book get(int id) {
        String sql = "SELECT b.id, b.title, b.author, b.isbn, b.count_pages, b.publication_year, "
                   + "b.created_at, b.updated_at, "
                   + "c.id AS cat_id, c.name AS cat_name, c.state AS cat_state "
                   + "FROM book b "
                   + "LEFT JOIN category c ON b.category_id = c.id "
                   + "WHERE b.id=?";

        Book book = null;
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1, id);
            rs = db.executeSelect();

            if (rs.next()) { // s'il existe une ligne
                book = mapRow(rs);
            }
            db.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return book;
    }

    // GET ALL BY AUTHOR — Recherche par auteur

    @Override
    public List<Book> getAllByAuthor(String author) {
        // ILIKE = insensible à la casse | % = commence ou finit par n'importe quoi
        String sql = "SELECT b.id, b.title, b.author, b.isbn, b.count_pages, b.publication_year, "
                   + "b.created_at, b.updated_at, "
                   + "c.id AS cat_id, c.name AS cat_name, c.state AS cat_state "
                   + "FROM book b "
                   + "LEFT JOIN category c ON b.category_id = c.id "
                   + "WHERE b.author ILIKE ?";

        List<Book> books = new ArrayList<>();
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, "%" + author + "%"); // ex: "%Hugo%" trouve "Victor Hugo"
            rs = db.executeSelect();

            while (rs.next()) {
                books.add(mapRow(rs));
            }
            db.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return books;
    }


    // GET ALL BY CATEGORY — Recherche par nom de catégorie

    @Override
    public List<Book> getAllByCategory(String categoryName) {
        String sql = "SELECT b.id, b.title, b.author, b.isbn, b.count_pages, b.publication_year, "
                   + "b.created_at, b.updated_at, "
                   + "c.id AS cat_id, c.name AS cat_name, c.state AS cat_state "
                   + "FROM book b "
                   + "LEFT JOIN category c ON b.category_id = c.id "
                   + "WHERE c.name ILIKE ?";

        List<Book> books = new ArrayList<>();
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, "%" + categoryName + "%");
            rs = db.executeSelect();

            while (rs.next()) {
                books.add(mapRow(rs));
            }
            db.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return books;
    }


    // GET ALL BY PUBLICATION YEAR — Recherche par année

    @Override
    public List<Book> getAllByPublicationYear(int year) {
        String sql = "SELECT b.id, b.title, b.author, b.isbn, b.count_pages, b.publication_year, "
                   + "b.created_at, b.updated_at, "
                   + "c.id AS cat_id, c.name AS cat_name, c.state AS cat_state "
                   + "FROM book b "
                   + "LEFT JOIN category c ON b.category_id = c.id "
                   + "WHERE b.publication_year = ?";

        List<Book> books = new ArrayList<>();
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1, year);
            rs = db.executeSelect();

            while (rs.next()) {
                books.add(mapRow(rs));
            }
            db.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return books;
    }

    // =========================================================
    // METHODE PRIVÉE UTILITAIRE — Transforme une ligne SQL en objet Book
    // Utilisée par : getAll, get, getAllByAuthor, getAllByCategory, getAllByPublicationYear
    // =========================================================
    private Book mapRow(ResultSet rs) throws Exception {
        // 1. Reconstruire la catégorie à partir des colonnes JOIN
        Category category = new Category();
        category.setId(rs.getInt("cat_id"));
        category.setName(rs.getString("cat_name"));
        category.setState(rs.getBoolean("cat_state"));

        // 2. Reconstruire le livre
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setIsbn(rs.getString("isbn"));
        book.setCountPages(rs.getInt("count_pages"));
        book.setPublicationYear(rs.getInt("publication_year"));
        book.setCategory(category); // on attache la catégorie au livre
        book.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        book.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

        return book;
    }
}
