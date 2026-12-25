package pojo;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class GuardLog {
    private final String guardName;
    private final LocalDateTime loginTime, logoutTime;   // logoutTime null = not logged out

    public GuardLog(String guardName, LocalDateTime loginTime, LocalDateTime logoutTime) {
        this.guardName = guardName;
        this.loginTime = loginTime;
        this.logoutTime = logoutTime;
    }
    public String getGuardName() { return guardName; }
    public LocalDateTime getLoginTime() { return loginTime; }
    public LocalDateTime getLogoutTime() { return logoutTime; }
}
