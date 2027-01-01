package todo;

import todo.application.*;
import todo.application.repository.*;
import todo.domain.*;
import todo.infra.*;
import java.util.*;

public final class RepositoryContractTest {
    private static int checks;
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Repository contract failed");
        checks++;
    }
    private static void failure(Runnable r) {
        try { r.run(); throw new AssertionError("Expected DataAccessException"); }
        catch (DataAccessException expected) { checks++; }
    }
    public static void main(String[] args) {
        var users=new InMemoryUserRepository();
        var lists=new InMemoryListRepository();
        var tasks=new InMemoryTaskRepository();
        var name=new Username("alice");
        check(users.findByUsername(name).isEmpty());
        check(lists.findById(100).isEmpty() && lists.findByOwner(100).isEmpty());
        check(tasks.findById(100).isEmpty() && tasks.findByList(100).isEmpty());
        User user=users.create(name,PasswordHash.create("password1"));
        check(users.findByUsername(name).get().equals(user));
        failure(() -> users.create(name,PasswordHash.create("password2")));
        TodoList list=lists.create(user.id(),new ListName("Work"));
        failure(() -> lists.create(user.id(),new ListName("Work")));
        check(lists.findByOwner(user.id()).size()==1);
        Task task=tasks.create(list.id(),new TaskDetails("Test",Priority.LOW,null));
        failure(() -> tasks.replace(new Task(task.id(),999,task.details(),false)));
        check(tasks.findById(task.id()).get().equals(task));
        tasks.replace(task.changeStatus(true));
        check(tasks.findById(task.id()).get().completed());
        tasks.delete(task.id()); check(tasks.findById(task.id()).isEmpty());
        failure(() -> tasks.delete(task.id()));
        lists.delete(list.id()); failure(() -> lists.delete(list.id()));
        // Simulate a storage outage separately from an ordinary empty lookup.
        UserRepository broken=new UserRepository() {
            public Optional<User> findByUsername(Username n) { throw new DataAccessException("offline"); }
            public User create(Username n,PasswordHash h) { throw new DataAccessException("offline"); }
        };
        Session session=new Session();
        var accounts=new AccountService(broken,session);
        failure(() -> accounts.login("alice","password1"));
        check(!session.isSignedIn());
        failure(() -> accounts.register("alice","password1"));
        System.out.println("Repository contract assertions passed: "+checks);
    }
}
