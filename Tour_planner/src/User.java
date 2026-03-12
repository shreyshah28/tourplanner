import java.sql.Connection;
import java.util.Scanner;

class User {
    String name;
    Long phone;
    String email;
    Scanner sc=new Scanner(System.in);
    Connection con;

    User(String name, Long phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                ", phone=" + phone +
                ", email='" + email + '\'' +
                '}';
    }
}
