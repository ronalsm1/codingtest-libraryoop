import java.time.LocalDate;

class Member {
    private String memberId;
    private String name;
    private String email;
    private String phoneNumber;
    private int registrationYear;
    private String membershipType;
    private static int totalMembers = 0;

    public Member() {
        this.memberId = generateId();
    }

    public Member(String name, String email, String phoneNumber, int registrationYear, String membershipType) {
        this.memberId = generateId();
        setName(name);
        setEmail(email);
        setPhoneNumber(phoneNumber);
        setRegistrationYear(registrationYear);
        setMembershipType(membershipType);
    }

    private String generateId() {
        totalMembers++;
        return String.format("MBR%03d", totalMembers);
    }

    public void displayInfo() {
        String star = "";
        if (membershipType.equals("Platinum")) star = " ⭐⭐⭐";
        else if (membershipType.equals("Gold")) star = " ⭐⭐";
        else if (membershipType.equals("Silver")) star = " ⭐";

        System.out.println("[" + memberId + "] " + name);
        System.out.println("Email         : " + email);
        System.out.println("Phone         : " + phoneNumber);
        System.out.println("Membership    : " + membershipType + star);
        System.out.println("Tahun Daftar  : " + registrationYear);
        System.out.println("Durasi Member : " + getMembershipDuration() + " tahun");
        System.out.println("Batas Pinjam  : " + getMaxBorrowLimit() + " buku");
        System.out.println("Diskon Denda  : " + (int)(getMembershipDiscount() * 100) + "%");
        System.out.println("--------------------------------------------");
    }

    public void upgradeMembership(String newType) {
        if (this.membershipType.equals("Silver") && newType.equals("Gold")) {
            this.membershipType = "Gold";
        } else if (this.membershipType.equals("Gold") && newType.equals("Platinum")) {
            this.membershipType = "Platinum";
        } else if (this.membershipType.equals("Silver") && newType.equals("Platinum")) {
            this.membershipType = "Platinum";
        } else {
            this.membershipType = newType;
        }
    }

    public int getMaxBorrowLimit() {
        switch (membershipType) {
            case "Platinum": return 10;
            case "Gold": return 7;
            case "Silver": return 5;
            default: return 0;
        }
    }

    public int getMembershipDuration() {
        int currentYear = LocalDate.now().getYear();
        return currentYear - registrationYear;
    }

    public double getMembershipDiscount() {
        switch (membershipType) {
            case "Platinum": return 0.50;
            case "Gold": return 0.30;
            case "Silver": return 0.10;
            default: return 0.0;
        }
    }

    public static int getTotalMembers() {
        return totalMembers;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Nama tidak boleh kosong");
        this.name = name;
    }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        if (!email.contains("@") || !email.contains(".")) throw new IllegalArgumentException("Email harus mengandung '@' dan '.'");
        this.email = email;
    }

    public String getPhoneNumber() { return phoneNumber; }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber.length() < 10 || phoneNumber.length() > 13) throw new IllegalArgumentException("Nomor telepon harus 10-13 digit");
        this.phoneNumber = phoneNumber;
    }

    public int getRegistrationYear() { return registrationYear; }

    public void setRegistrationYear(int registrationYear) {
        if (registrationYear < 2015 || registrationYear > 2025) throw new IllegalArgumentException("Tahun registrasi harus antara 2015 - 2025");
        this.registrationYear = registrationYear;
    }

    public String getMembershipType() { return membershipType; }

    public void setMembershipType(String membershipType) {
        if (!membershipType.equals("Silver") && !membershipType.equals("Gold") && !membershipType.equals("Platinum")) {
            throw new IllegalArgumentException("Tipe membership harus Silver, Gold, atau Platinum");
        }
        this.membershipType = membershipType;
    }
}