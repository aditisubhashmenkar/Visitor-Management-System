package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class Visitor {
    private int visitorId;
    private String visitorName;
    private String phone;
    private String email;
    private IdProof idProof;     // type of ID proof (enum), null if none saved
    private String idNumber;     // normalized ID number, "" if none

    public Visitor(int visitorId, String visitorName, String phone, String email, IdProof idProof, String idNumber) {
        this.visitorId = visitorId;
        this.visitorName = visitorName;
        this.phone = phone;
        this.email = email;
        this.idProof = idProof;
        this.idNumber = idNumber == null ? "" : idNumber;
    }

    public void setVisitorName(String n) { this.visitorName = n; }
    public void setEmail(String e) { this.email = e; }
    public void setIdentity(IdProof type, String number) {
        this.idProof = type;
        this.idNumber = number == null ? "" : number;
    }

    public int getVisitorId() { return visitorId; }
    public String getVisitorName() { return visitorName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public IdProof getIdProof() { return idProof; }
    public String getIdNumber() { return idNumber; }

    /** Text for screens, e.g. "Aadhaar Card - 2345 6789 0123", or "-" if there is no ID proof. */
    public String getIdentityProof() { return IdProof.describe(idProof, idNumber); }

    @Override
    public String toString() {
        return visitorName + " (" + phone + ", ID: " + getIdentityProof() + ")";
    }
}
