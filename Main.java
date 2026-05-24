package main;

import entities.Book;
import entities.Category;
import services.IBook;
import services.impl.BookImpl;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        IBook dao = new BookImpl();

        // -------------------------------------------------------
        // On a besoin d'une Category existante pour créer un Book
        // (l'id 1 doit exister dans ta table category)
        // -------------------------------------------------------
        Category cat = new Category();
        cat.setId(1); // id d'une catégorie déjà en BD (ex: "Conte")

        // TEST 1 : CREATE

        Book book = new Book();
        book.setTitle("Les Misérables");
        book.setAuthor("Victor Hugo");
        book.setIsbn("978-2-07-040850-4");
        book.setCountPages(1900);
        book.setPublicationYear(1862);
        book.setCategory(cat);

        int create = dao.create(book);
        System.out.println("CREATE : " + (create == 1 ? "Succes !" : "Echec"));

        // TEST 2 : GET ALL

        List<Book> tous = dao.getAll();
        System.out.println("\nGET ALL — " + tous.size() + " livre(s) :");
        for (Book b : tous) {
            System.out.println("  [" + b.getId() + "] " + b.getTitle() + " — " + b.getAuthor());
        }


        // TEST 3 : GET (un seul livre par id)

        Book unLivre = dao.get(1);
        if (unLivre != null) {
            System.out.println("\nGET id=1 : " + unLivre.getTitle() + " (" + unLivre.getAuthor() + ")");
        } else {
            System.out.println("\nGET id=1 : aucun livre trouvé");
        }

        // TEST 4 : UPDATE (modifier le livre d'id=1)

        if (unLivre != null) {
            unLivre.setTitle("Les Misérables — Edition révisée");
            unLivre.setCountPages(2000);
            int update = dao.update(unLivre);
            System.out.println("\nUPDATE id=1 : " + (update == 1 ? "Succes !" : "Echec"));
        }

        // TEST 5 : RECHERCHE PAR AUTEUR

        List<Book> parAuteur = dao.getAllByAuthor("Hugo");
        System.out.println("\ngetAllByAuthor('Hugo') : " + parAuteur.size() + " résultat(s)");
        for (Book b : parAuteur) {
            System.out.println("  " + b.getTitle());
        }

        // TEST 6 : RECHERCHE PAR CATEGORIE

        List<Book> parCat = dao.getAllByCategory("Conte");
        System.out.println("\ngetAllByCategory('Conte') : " + parCat.size() + " résultat(s)");
        for (Book b : parCat) {
            System.out.println("  " + b.getTitle());
        }
        // TEST 7 : RECHERCHE PAR ANNÉE

        List<Book> parAnnee = dao.getAllByPublicationYear(1862);
        System.out.println("\ngetAllByPublicationYear(1862) : " + parAnnee.size() + " résultat(s)");
        for (Book b : parAnnee) {
            System.out.println("  " + b.getTitle());
        }

        // -------------------------------------------------------
        // TEST 8 : DELETE (supprimer le livre d'id=1)
        // -------------------------------------------------------
        // int delete = dao.delete(1);
        // System.out.println("\nDELETE id=1 : " + (delete == 1 ? "Succes !" : "Echec"));
        // (commenté pour ne pas supprimer à chaque test — décommente quand tu veux tester)
    }
}
