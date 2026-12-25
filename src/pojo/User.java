package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public abstract class User {
    private int userId;
    private String name;
    private String email;
    private String phone;
    private String password;
    private int age;            // 0 = not given (the Admin has no age)

    public User(int userId, String name, String email, String phone, String password, int age) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.age = age;
    }

    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public int getAge() { return age; }
}
