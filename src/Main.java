import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    static List<Member> members = new ArrayList<>();
    static List<Book> books = new ArrayList<>();
    static List<Transaction> transactions = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("LIBRARY MANAGEMENT SYSTEM (INDONESIA)");
        System.out.println("============================================");

        System.out.println("\n=== REGISTRASI ANGGOTA ===");
        addMember(new Member("Budi Santoso", "budi.s@email.com", "081234567890", 2020, "Platinum"));
        addMember(new Member("Siti Aminah", "siti.aminah@email.com", "081298765432", 2022, "Gold"));
        addMember(new Member("Andi Pratama", "andi.p@email.com", "081223456789", 2024, "Silver"));
        addMember(new Member("Rina Wulandari", "rina.w@email.com", "081287654321", 2021, "Gold"));

        System.out.println("\n=== REGISTRASI BUKU ===");
        addBook(new Book("Laskar Pelangi", "Andrea Hirata", "Fiction", 2005, 5));
        addBook(new Book("Logika Pemrograman Java", "Abdul Kadir", "Technology", 2014, 8));
        addBook(new Book("Sejarah Indonesia Modern", "M.C. Ricklefs", "History", 2008, 6));
        addBook(new Book("Bumi Manusia", "Pramoedya A. Toer", "Fiction", 1980, 4));
        addBook(new Book("Sistem Informasi Manajemen", "Jogiyanto HM", "Technology", 2005, 3));
        addBook(new Book("Filosofi Teras", "Henry Manampiring", "Non-Fiction", 2018, 10));

        System.out.println("\n=== TRANSAKSI PEMINJAMAN ===");
        borrowBook(members.get(0), books.get(1), "01-12-2025", 14);
        borrowBook(members.get(1), books.get(0), "05-12-2025", 14);
        borrowBook(members.get(2), books.get(2), "10-11-2025", 14);
        borrowBook(members.get(3), books.get(3), "20-11-2025", 14);

        System.out.println("\n=== PENGEMBALIAN BUKU ===");
        returnBook(transactions.get(2), "04-12-2025");
        returnBook(transactions.get(3), "03-12-2025");

        System.out.println("\n============================================");
        System.out.println("DAFTAR ANGGOTA PERPUSTAKAAN");
        System.out.println("============================================");
        for (Member m : members) m.displayInfo();
        System.out.println("Total Anggota Terdaftar: " + Member.getTotalMembers());

        System.out.println("\n============================================");
        System.out.println("DAFTAR KOLEKSI BUKU");
        System.out.println("============================================");
        for (Book b : books) b.displayBookInfo();
        System.out.println("Total Buku Terdaftar: " + Book.getTotalBooks());

        System.out.println("\n============================================");
        System.out.println("DAFTAR TRANSAKSI PEMINJAMAN");
        System.out.println("============================================");
        for (Transaction t : transactions) t.displayTransaction();

        System.out.println("\n============================================");
        System.out.println("STATISTIK SISTEM");
        System.out.println("============================================");
        displayStatistics();

        System.out.println("\n=== TEST UPGRADE MEMBERSHIP ===");
        Member andi = members.get(2);
        andi.upgradeMembership("Gold");
        System.out.println("✓ " + andi.getName() + " berhasil di-upgrade ke Gold!");
        System.out.println("Batas Pinjam Baru: " + andi.getMaxBorrowLimit() + " buku | Diskon Denda Baru: " + (int)(andi.getMembershipDiscount()*100) + "%");

        System.out.println("\n=== TEST VALIDASI ===");
        testValidation();

        System.out.println("\n============================================");
        System.out.println("PROGRAM SELESAI");
        System.out.println("============================================");
    }

    static void addMember(Member m) {
        members.add(m);
        System.out.println("✓ Anggota berhasil ditambahkan: " + m.getMemberId() + " - " + m.getName() + " (" + m.getMembershipType() + ")");
    }

    static void addBook(Book b) {
        books.add(b);
        System.out.println("✓ Buku berhasil ditambahkan: " + b.getBookId() + " - \"" + b.getTitle() + "\" by " + b.getAuthor());
    }

    static void borrowBook(Member m, Book b, String date, int duration) {
        if (b.borrowBook()) {
            Transaction trx = new Transaction(m, b, date, duration);
            transactions.add(trx);
            System.out.println("✓ Peminjaman berhasil: " + m.getName() + " meminjam \"" + b.getTitle() + "\"");
        } else {
            System.out.println("✗ Gagal: Buku tidak tersedia");
        }
    }

    static void returnBook(Transaction trx, String date) {
        trx.processReturn(date);
        Member m = trx.getMember();
        Book b = trx.getBook();
        System.out.println("✓ " + m.getName() + " mengembalikan \"" + b.getTitle() + "\"");
        System.out.println("Tanggal Kembali: " + date + " | " + (trx.isLate() ? "Terlambat: " + (int)(trx.getLateFee() / (2000 * (1-m.getMembershipDiscount()))) + " hari" : "Tepat Waktu"));
        System.out.println("Denda: Rp " + (int)trx.getLateFee());
    }

    static void displayStatistics() {
        System.out.println("Total Anggota Terdaftar    : " + Member.getTotalMembers() + " orang");
        System.out.println("Total Buku Tersedia        : " + Book.getTotalBooks() + " judul");
        System.out.println("Total Transaksi            : " + Transaction.getTotalTransactions() + " transaksi");

        long activeTrx = transactions.stream().filter(t -> !t.isReturned()).count();
        long lateTrx = transactions.stream().filter(t -> t.isLate()).count();
        double totalFine = transactions.stream().mapToDouble(Transaction::getLateFee).sum();

        System.out.println("Transaksi Aktif            : " + activeTrx + " peminjaman");
        System.out.println("Transaksi Terlambat        : " + lateTrx + " peminjaman");
        System.out.println("Total Denda Terkumpul      : Rp " + (int)totalFine);

        Map<Member, Long> memberCounts = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getMember, Collectors.counting()));
        Member topMember = memberCounts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);

        Map<Book, Long> bookCounts = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getBook, Collectors.counting()));
        Book topBook = bookCounts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);

        if (topMember != null) System.out.println("\nAnggota Paling Aktif       : " + topMember.getName() + " (" + topMember.getMembershipType() + ")");
        if (topBook != null) System.out.println("Buku Paling Populer        : " + topBook.getTitle() + " (" + topBook.getCategory() + ")");
    }

    static void testValidation() {
        try {
            new Member("Error", "invalidentity", "0812", 2020, "Gold");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
        }

        try {
            new Member("Error", "test@mail.com", "123", 2020, "Gold");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
        }

        try {
            new Member("Error", "test@mail.com", "081234567890", 2020, "Diamond");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
        }

        Book limited = new Book("Buku Langka", "X", "History", 2000, 0);
        if (!limited.borrowBook()) {
            System.out.println("✗ Error: Buku tidak tersedia untuk dipinjam");
        }

        try {
            new Book("Masa Depan", "X", "Fiction", 2050, 5);
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }
}