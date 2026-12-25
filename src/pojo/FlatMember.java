package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

/**
 * A person who lives in a flat (the resident or a family member).
 * Everyone in the flat can approve or reject its visitors and pre-approve new ones.
 */
public abstract class FlatMember extends User {
    private String flatNo;
    private String relation;   // Owner / Tenant for a resident, Wife / Son / Father ... for a family member

    public FlatMember(int userId, String name, String email, String phone, String password, String flatNo,
                      String relation, int age) {
        super(userId, name, email, phone, password, age);
        this.flatNo = flatNo;
        this.relation = relation == null ? "" : relation;
    }

    public String getFlatNo() { return flatNo; }
    public String getRelation() { return relation; }

    /** "Resident" or "Family member". */
    public abstract String getRoleLabel();
}
