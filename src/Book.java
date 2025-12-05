import java.time.LocalDate;
import java.util.List;

class Book {
    private String bookId;
    private String title;
    private String author;
    private String category;
    private int publicationYear;
    private boolean isAvailable; // Logic based on copies
    private int totalCopies;
    private int availableCopies;
    private static int totalBooks = 0;

    public Book() {
        this.bookId = generateId();
    }

    public Book(String title, String author, String category, int publicationYear, int totalCopies) {
        this.bookId = generateId();
        setTitle(title);
        setAuthor(author);
        setCategory(category);
        setPublicationYear(publicationYear);
        setTotalCopies(totalCopies);
        this.availableCopies = totalCopies; // Awalnya full
    }

    private String generateId() {
        totalBooks++;
        return String.format("BK%03d", totalBooks);
    }

    public void displayBookInfo() {
        System.out.println("[" + bookId + "] " + title);
        System.out.println("Penulis       : " + author);
        System.out.println("Kategori      : " + category);
        System.out.println("Tahun Terbit  : " + publicationYear);
        System.out.println("Umur Buku     : " + getBookAge() + " tahun");
        System.out.println("Total Copy    : " + totalCopies + " eksemplar");

        String statusSymbol = availableCopies > 5 ? "✓" : "⚠️";
        if (availableCopies == 0) statusSymbol = "❌";

        System.out.print("Tersedia      : " + availableCopies + " eksemplar | Status: " + getAvailabilityStatus() + " " + statusSymbol);

        if (isNewRelease()) System.out.print(" [NEW RELEASE]");
        System.out.println("\n--------------------------------------------");
    }

    public boolean borrowBook() {
        if (availableCopies > 0) {
            availableCopies--;
            return true;
        }
        return false;
    }

    public void returnBook() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
    }

    public int getBookAge() {
        return LocalDate.now().getYear() - publicationYear;
    }

    public boolean isNewRelease() {
        return getBookAge() <= 2;
    }

    public String getAvailabilityStatus() {
        if (availableCopies > 5) return "Banyak Tersedia";
        if (availableCopies > 0) return "Terbatas";
        return "Tidak Tersedia";
    }

    public static int getTotalBooks() {
        return totalBooks;
    }

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }

    public void setTitle(String title) {
        if (title == null || title.isEmpty()) throw new IllegalArgumentException("Judul tidak boleh kosong");
        this.title = title;
    }

    public String getAuthor() { return author; }

    public void setAuthor(String author) {
        if (author == null || author.isEmpty()) throw new IllegalArgumentException("Penulis tidak boleh kosong");
        this.author = author;
    }

    public String getCategory() { return category; }

    public void setCategory(String category) {
        // Simple validation list
        List<String> validCats = List.of("Fiction", "Non-Fiction", "Science", "Technology", "History");
        if (!validCats.contains(category)) throw new IllegalArgumentException("Kategori tidak valid");
        this.category = category;
    }

    public int getPublicationYear() { return publicationYear; }

    public void setPublicationYear(int year) {
        if (year < 1900 || year > 2025) throw new IllegalArgumentException("Tahun terbit harus 1900-2025");
        this.publicationYear = year;
    }

    public int getTotalCopies() { return totalCopies; }

    public void setTotalCopies(int total) {
        if (total < 0) throw new IllegalArgumentException("Total copy tidak boleh negatif");
        this.totalCopies = total;
    }

    public int getAvailableCopies() { return availableCopies; }
}