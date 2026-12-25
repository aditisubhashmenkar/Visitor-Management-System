package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;


public class Visit {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private int visitId;
    private Visitor visitor;
    private Resident resident;
    private String purpose;
    private LocalDateTime visitDateTime;
    private ApprovalStatus status;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String visitorType = "Guest";
    private String vehicleNo = "";
    private String vehicleType = "";
    private String registeredBy = "";   // guard who registered the entry at the gate
    private String checkInBy = "";      // guard who checked the visitor in
    private String checkOutBy = "";     // guard who checked the visitor out
    private String decidedBy = "";     // who approved or rejected it, e.g. "Anita (Family member)"

    public Visit(int visitId, Visitor visitor, Resident resident, String purpose, LocalDateTime visitDateTime) {
        this.visitId = visitId;
        this.visitor = visitor;
        this.resident = resident;
        this.purpose = purpose;
        this.visitDateTime = visitDateTime;
        this.status = ApprovalStatus.PENDING;
    }

    public int getVisitId() { return visitId; }
    public Visitor getVisitor() { return visitor; }
    public Resident getResident() { return resident; }
    public String getPurpose() { return purpose; }
    public LocalDateTime getVisitDateTime() { return visitDateTime; }
    public ApprovalStatus getStatus() { return status; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public LocalDateTime getCheckOutTime() { return checkOutTime; }

    public String getVisitorType() { return visitorType; }
    public String getVehicleNo() { return vehicleNo; }
    public String getVehicleType() { return vehicleType; }
    public String getRegisteredBy() { return registeredBy; }
    public String getCheckInBy() { return checkInBy; }
    public String getCheckOutBy() { return checkOutBy; }
    public void setRegisteredBy(String guard) { this.registeredBy = guard == null ? "" : guard; }
    public void setCheckInBy(String guard) { this.checkInBy = guard == null ? "" : guard; }
    public void setCheckOutBy(String guard) { this.checkOutBy = guard == null ? "" : guard; }
    public String getDecidedBy() { return decidedBy; }
    public void setDecidedBy(String who) { this.decidedBy = who == null ? "" : who; }

    public void setEntryDetails(String type, String vehicleNo, String vehicleType) {
        this.visitorType = type;
        this.vehicleNo = vehicleNo;
        this.vehicleType = vehicleType;
    }

    /** Time between check-in and check-out (or until now if the visitor is still inside). */
    public Duration getStayDuration() {
        if (checkInTime == null) return null;
        LocalDateTime end = checkOutTime != null ? checkOutTime : LocalDateTime.now().withNano(0);
        return Duration.between(checkInTime, end);
    }

    public static String formatDuration(Duration d) {
        long s = d.getSeconds();
        return String.format("%dh %dm %ds", s / 3600, (s % 3600) / 60, s % 60);
    }

    public String getStayText() {
        Duration d = getStayDuration();
        if (d == null) return "-";
        return formatDuration(d) + (checkOutTime == null ? " (so far)" : "");
    }

    public void markCheckIn() {
        checkInTime = LocalDateTime.now().withNano(0);
        status = ApprovalStatus.CHECKED_IN;
    }

    public void markCheckOut() {
        checkOutTime = LocalDateTime.now().withNano(0);
        status = ApprovalStatus.COMPLETED;
    }

    public void updateStatus(ApprovalStatus newStatus) { this.status = newStatus; }

    // used only when loading from file
    public void restore(ApprovalStatus s, LocalDateTime in, LocalDateTime out) {
        this.status = s; this.checkInTime = in; this.checkOutTime = out;
    }

    @Override
    public String toString() {
        return String.format("#%d | %s | Flat %s (%s) | %s (%s) | Vehicle: %s | Registered: %s | %s | In: %s | Out: %s | Stay: %s",
            visitId, visitor.getVisitorName(), resident.getFlatNo(), resident.getName(), purpose, visitorType,
            vehicleNo.isEmpty() ? "-" : vehicleNo + " " + vehicleType,
            visitDateTime.format(FMT), status,
            checkInTime == null ? "-" : checkInTime.format(FMT),
            checkOutTime == null ? "-" : checkOutTime.format(FMT), getStayText());
    }
}
