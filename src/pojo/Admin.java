package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class Admin extends User {
    public Admin(int userId, String name, String email, String phone, String password) {
        super(userId, name, email, phone, password, 0);
    }
}
