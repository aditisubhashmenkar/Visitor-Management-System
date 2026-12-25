package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class SecurityGuard extends User {
    public SecurityGuard(int userId, String name, String email, String phone, String password, int age) {
        super(userId, name, email, phone, password, age);
    }
}
