package todo;

import todo.application.*;
import todo.domain.*;
import todo.cli.ConsoleUi;
import java.io.*;
import java.time.*;
import java.util.*;

public final class AcceptanceTest {
    private static int checks;
    private static void check(boolean condition, String why) {
        if (!condition) throw new AssertionError(why);
        checks++;
    }
    private static void rejected(Runnable r, String message) {
        try { r.run(); throw new AssertionError("Expected rejection: " + message); }
        catch (RuleViolation e) { check(e.getMessage().contains(message), "Wrong rejection: " + e.getMessage()); }
    }
    private static void story(int n) { System.out.printf("US%02d PASS%n", n); }
    private static final class MutableClock extends Clock {
        private LocalDate day = LocalDate.of(2027, 1, 1);
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(instant(), zone); }
        public Instant instant() { return day.atStartOfDay(ZoneOffset.UTC).toInstant(); }
    }
    public static void main(String[] args) {
        MutableClock clock = new MutableClock();
        AppServices app = Main.create(clock);
        var a = app.accounts(); var l = app.lists(); var t = app.tasks();
        LocalDate jan1 = clock.day, jan2 = jan1.plusDays(1), jan3 = jan1.plusDays(2);
        // US1
        rejected(() -> a.register(" ", "password1"), "Username");
        rejected(() -> a.register("alice", "short"), "8 characters");
        a.register(" alice ", "password1");
        rejected(() -> a.register("alice", "password2"), "already exists");
        check(!a.isSignedIn(), "Registration must not log in");
        var h = PasswordHash.create("password1");
        check(!h.value().contains("password1") && h.matches("password1") && !h.matches("wrong"), "hash");
        check(!h.value().equals(PasswordHash.create("password1").value()), "salt");
        story(1);
        // US2
        rejected(() -> a.login("alice", "wrong"), "Incorrect");
        rejected(() -> a.login("nobody", "password1"), "Incorrect");
        check(!a.isSignedIn(), "failed login leaves guest");
        a.login(" alice ", "password1"); check(a.isSignedIn(), "login");
        story(2);
        // US3 and shared guest access
        a.logout(); check(!a.isSignedIn(), "logout");
        rejected(() -> l.createList("X"), "Login required");
        rejected(l::viewLists, "Login required");
        rejected(() -> l.deleteList(1), "Login required");
        rejected(() -> t.addTask(1,"X",Priority.LOW,null), "Login required");
        rejected(() -> t.viewTasks(1), "Login required");
        rejected(() -> t.editTask(1,"X",null,null,false), "Login required");
        rejected(() -> t.changeStatus(1,true), "Login required");
        rejected(() -> t.deleteTask(1,true), "Login required");
        rejected(t::viewOverdue, "Login required");
        a.login("alice","password1"); story(3);
        // US4
        rejected(() -> l.createList(" "), "1-40");
        rejected(() -> l.createList("X".repeat(41)), "1-40");
        check(l.viewLists().isEmpty(), "initial lists empty");
        long study = l.createList(" Study ").id(), empty = l.createList("Empty").id();
        rejected(() -> l.createList("Study"), "already exists");
        check(l.viewLists().size()==2 && l.viewLists().get(0).name().equals("Study"), "trim & duplicate");
        long boundary = l.createList("x".repeat(40)).id(); l.deleteList(boundary);
        story(4);
        // US5
        check(l.viewLists().stream().allMatch(x -> x.remaining()==0), "empty count");
        story(5);
        // US6
        l.deleteList(empty); check(l.viewLists().size()==1, "delete empty");
        rejected(() -> l.deleteList(999), "مورد یافت نشد");
        // US7
        rejected(() -> t.addTask(study," ",Priority.LOW,null), "1-80");
        rejected(() -> t.addTask(study,"a".repeat(81),Priority.LOW,null), "1-80");
        rejected(() -> t.addTask(study,"X",null,null), "Priority");
        rejected(() -> t.addTask(study,"X",Priority.LOW,jan1.minusDays(1)), "today");
        rejected(() -> t.addTask(999,"X",Priority.LOW,null), "مورد یافت نشد");
        check(t.viewTasks(study).isEmpty(), "reject add atomically");
        Task first = t.addTask(study," Essay ",Priority.HIGH,jan1);
        Task second = t.addTask(study,"Essay",Priority.MEDIUM,jan1);
        Task third = t.addTask(study,"Read",Priority.LOW,jan2);
        Task none = t.addTask(study,"No deadline",Priority.MEDIUM,null);
        Task future = t.addTask(study,"Future",Priority.MEDIUM,jan3);
        check(first.details().title().equals("Essay") && !first.completed() && first.id()!=second.id(), "task defaults and duplicate titles");
        check(l.viewLists().get(0).remaining()==5, "count after add");
        rejected(() -> l.deleteList(study), "empty lists");
        story(6); story(7);
        // US8
        check(t.viewTasks(study).size()==5 && none.details().dueDate()==null, "view fields");
        rejected(() -> t.viewTasks(999), "مورد یافت نشد");
        story(8);
        // US9
        rejected(() -> t.editTask(first.id(),"New title",Priority.LOW,jan1.minusDays(1),true), "today");
        rejected(() -> t.editTask(first.id()," ",Priority.LOW,null,true), "1-80");
        check(t.viewTasks(study).get(0).equals(first), "invalid edit has no partial changes");
        Task changed=t.editTask(none.id(),"Edited",Priority.HIGH,jan2,true);
        check(changed.details().dueDate().equals(jan2) && changed.details().title().equals("Edited"), "edit");
        check(t.editTask(none.id(),null,null,null,true).details().dueDate()==null, "remove deadline");
        t.changeStatus(first.id(),true);
        rejected(() -> t.editTask(first.id(),"changed",null,null,false), "Completed");
        story(9);
        // US10
        check(l.viewLists().get(0).remaining()==4, "done decreases count");
        rejected(() -> t.changeStatus(first.id(),true), "already");
        t.changeStatus(first.id(),false);
        check(l.viewLists().get(0).remaining()==5, "reopen increases count");
        story(10);
        // US11
        check(!t.deleteTask(none.id(),false) && t.viewTasks(study).size()==5,"cancel");
        check(t.deleteTask(none.id(),true), "delete incomplete");
        t.changeStatus(future.id(),true);
        check(t.deleteTask(future.id(),true), "delete completed");
        long doneOnly = l.createList("Done only").id();
        var doneTask=t.addTask(doneOnly,"done",Priority.LOW,null);
        t.changeStatus(doneTask.id(),true);
        rejected(() -> l.deleteList(doneOnly), "empty lists");
        story(11);
        // US12
        check(t.viewOverdue().isEmpty(), "today isn't overdue");
        clock.day=jan3;
        long otherList=l.createList("Other").id();
        Task fourth=t.addTask(otherList,"Today",Priority.HIGH,jan3);
        check(t.viewOverdue().stream().map(o -> o.task().id()).toList().equals(List.of(first.id(),second.id(),third.id())), "overdue ordering and exclusion");
        t.changeStatus(second.id(),true);
        check(t.viewOverdue().stream().map(o -> o.task().id()).toList().equals(List.of(first.id(),third.id())), "ignore completed");
        clock.day=jan3.plusDays(1);
        check(t.viewOverdue().get(2).listName().equals("Other") && t.viewOverdue().get(2).task().id()==fourth.id(), "list names/all lists");
        story(12);
        // Ownership: same name in separate accounts, every ID-based operation.
        a.logout(); a.register("bob","password2"); a.login("bob","password2");
        check(l.viewLists().isEmpty() && t.viewOverdue().isEmpty(), "no cross-account leak");
        l.createList("Study");
        rejected(() -> l.deleteList(study), "مورد یافت نشد");
        rejected(() -> t.addTask(study,"X",Priority.LOW,null), "مورد یافت نشد");
        rejected(() -> t.viewTasks(study), "مورد یافت نشد");
        rejected(() -> t.editTask(first.id(),"X",Priority.HIGH,null,true), "مورد یافت نشد");
        rejected(() -> t.changeStatus(first.id(),true), "مورد یافت نشد");
        rejected(() -> t.deleteTask(first.id(),true), "مورد یافت نشد");
        a.logout(); a.login("alice","password1");
        check(t.viewTasks(study).size()==3 && t.viewTasks(study).get(0).details().title().equals("Essay"), "foreign actions did not mutate");
        // End-to-end CLI parsing and display.
        String input="1\ncliuser\npassword1\n2\ncliuser\npassword1\n4\nWork\n7\n1\nBad date\nHIGH\n2027-02-30\n7\n1\nGood\nLOW\n\n8\n1\n5\n3\n5\n0\n";
        StringWriter output=new StringWriter();
        new ConsoleUi(Main.create(clock),new StringReader(input),new PrintWriter(output,true)).run();
        String transcript=output.toString();
        check(transcript.contains("Invalid Gregorian date") && transcript.contains("بدون مهلت")
                && transcript.contains("remaining: 1") && transcript.contains("Login required"), "CLI behavior");
        System.out.println("Shared ownership, validation, and CLI checks PASS");
        System.out.println("Total assertions passed: "+checks);
    }
}
