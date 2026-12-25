package main;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import pojo.*;
import helper.*;
import dao.*;

class SearchMenu {
    /** Search visitor: choose mobile or name, then type the value. */
    static void show() {
        while (true) {
            ConsoleUI.menu("SEARCH VISITOR", null, "1. Search by mobile number", "2. Search by name", "0. Back");
            String c = ConsoleInput.ask("Choose: ");
            java.util.List<Visit> found;
            String q;
            if (c.equals("1")) { q = ConsoleInput.ask("Enter mobile number: "); found = VisitDAO.searchByMobile(q); }
            else if (c.equals("2")) { q = ConsoleInput.ask("Enter name: "); found = VisitDAO.searchByName(q); }
            else if (c.equals("0")) return;
            else { ConsoleUI.error("Invalid choice."); continue; }
            if (q.trim().isEmpty()) { ConsoleUI.error("Nothing entered."); continue; }
            ConsoleUI.visitTable("SEARCH RESULTS FOR \"" + q + "\"", found);
        }
    }

}
