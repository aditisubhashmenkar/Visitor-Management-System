package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

/** A family member added by a resident (owner or tenant). Can log in and approve or reject visitors of the flat. */
public class FamilyMember extends FlatMember {
    private int residentId;    // userId of the resident who added this person (0 = older data, shown to every resident of the flat)

    public FamilyMember(int userId, String name, String email, String phone, String password, String flatNo,
                        String relation, int age, int residentId) {
        super(userId, name, email, phone, password, flatNo, relation, age);   // relation and age are kept in FlatMember / User
        this.residentId = residentId;
    }

    public int getResidentId() { return residentId; }

    @Override
    public String getRoleLabel() { return "Family member"; }
}
