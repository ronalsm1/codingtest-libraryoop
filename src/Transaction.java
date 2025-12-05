import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

class Transaction {
    private String transactionId;
    private Member member;
    private Book book;
    private String borrowDate; // DD-MM-YYYY
    private String dueDate;    // DD-MM-YYYY
    private String returnDate; // DD-MM-YYYY or null
    private int daysLate;
    private double lateFee;
    private static int totalTransactions = 0;
    private static final double LATE_FEE_PER_DAY = 2000.0;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public Transaction(Member member, Book book, String borrowDate, int borrowDurationDays) {
        this.transactionId = String.format("TRX%03d", ++totalTransactions);
        this.member = member;
        this.book = book;
        this.borrowDate = borrowDate;

        // Calculate due date
        LocalDate start = LocalDate.parse(borrowDate, formatter);
        this.dueDate = start.plusDays(borrowDurationDays).format(formatter);

        this.returnDate = null;
        this.daysLate = 0;
        this.lateFee = 0;
    }

    public void processReturn(String returnDateStr) {
        this.returnDate = returnDateStr;

        LocalDate due = LocalDate.parse(this.dueDate, formatter);
        LocalDate returned = LocalDate.parse(returnDateStr, formatter);

        if (returned.isAfter(due)) {
            this.daysLate = (int) ChronoUnit.DAYS.between(due, returned);
            calculateLateFee();
        } else {
            this.daysLate = 0;
            this.lateFee = 0;
        }

        book.returnBook();
    }

    public void calculateLateFee() {
        double grossFee = daysLate * LATE_FEE_PER_DAY;
        double discount = member.getMembershipDiscount();
        this.lateFee = grossFee * (1 - discount);
    }

    public void displayTransaction() {
        System.out.println("[" + transactionId + "] " + getTransactionStatus().toUpperCase());
        System.out.println("Peminjam      : " + member.getName() + " (" + member.getMemberId() + ") - " + member.getMembershipType());
        System.out.println("Buku          : " + book.getTitle() + " (" + book.getBookId() + ")");
        System.out.println("Tgl Pinjam    : " + borrowDate);
        System.out.println("Tgl Tempo     : " + dueDate);

        if (returnDate != null) {
            System.out.println("Tgl Kembali   : " + returnDate);
            if (daysLate > 0) {
                System.out.println("Terlambat     : " + daysLate + " hari");
                // Menghitung denda sebelum diskon untuk display (opsional, agar mirip contoh)
                double grossFee = daysLate * LATE_FEE_PER_DAY;
                System.out.println("Denda         : Rp " + (int)lateFee + " (Rp " + (int)grossFee + " - diskon " + (int)(member.getMembershipDiscount()*100) + "%)");
            } else {
                System.out.println("Terlambat     : 0 hari");
                System.out.println("Denda         : Rp 0");
            }
        } else {
            if (isOverdue(LocalDate.now().format(formatter))) {
                System.out.println("Status        : TERLAMBAT!");
            } else {
                LocalDate now = LocalDate.now();
                System.out.println("Status        : Masih Dipinjam");
            }
        }
        System.out.println("--------------------------------------------");
    }

    public boolean isOverdue(String currentDateStr) {
        if (returnDate != null) return false;
        LocalDate current = LocalDate.parse(currentDateStr, formatter);
        LocalDate due = LocalDate.parse(dueDate, formatter);
        return current.isAfter(due);
    }

    public String getTransactionStatus() {
        if (returnDate != null) {
            return daysLate > 0 ? "Selesai - Terlambat ⚠️" : "Selesai - Tepat Waktu ✓";
        }
        return "Aktif";
    }

    public static int getTotalTransactions() { return totalTransactions; }

    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public double getLateFee() { return lateFee; }
    public boolean isLate() { return daysLate > 0; }
    public boolean isReturned() { return returnDate != null; }
}