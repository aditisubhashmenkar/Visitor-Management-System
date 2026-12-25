package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class Resident extends FlatMember {

    public static final String OWNER = "Owner", TENANT = "Tenant";
    public Resident(int userId, String name, String email, String phone, String password, String flatNo, String occupancy, int age) {
        // the relation of a resident is Owner or Tenant (anything else becomes Owner)
        super(userId, name, email, phone, password, flatNo, TENANT.equalsIgnoreCase(occupancy) ? TENANT : OWNER, age);
    }

    public String getOccupancy() { return getRelation(); }

    @Override
    public String getRoleLabel() { return "Resident"; }
}
