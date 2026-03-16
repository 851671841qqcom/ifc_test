package com.school.service;

import com.school.entity.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class UserService {

    private final AtomicInteger idCounter = new AtomicInteger(10);
    private final List<User> userDB = new ArrayList<>(Arrays.asList(
        new User(1, "admin", "123456", "系统管理员", "admin", "admin@factory.com", "13900000001"),
        new User(2, "manager", "123456", "生产经理", "manager", "manager@factory.com", "13900000002"),
        new User(3, "worker", "123456", "张明", "worker", "zhangming@factory.com", "13900000003")
    ));

    public User findByUsername(String username) {
        return userDB.stream().filter(u -> u.getUsername().equals(username)).findFirst().orElse(null);
    }

    public User findById(Integer id) {
        return userDB.stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);
    }

    public boolean login(String username, String password) {
        User user = findByUsername(username);
        return user != null && user.getPassword().equals(password);
    }

    public List<User> findAll() {
        List<User> result = new ArrayList<>();
        for (User u : userDB) {
            User safe = new User(u.getId(), u.getUsername(), null, u.getName(), u.getRole(), u.getEmail(), u.getPhone());
            safe.setAvatar(u.getAvatar());
            result.add(safe);
        }
        return result;
    }

    public User update(Integer id, User user) {
        for (int i = 0; i < userDB.size(); i++) {
            if (userDB.get(i).getId().equals(id)) {
                User old = userDB.get(i);
                if (user.getName() != null) old.setName(user.getName());
                if (user.getEmail() != null) old.setEmail(user.getEmail());
                if (user.getPhone() != null) old.setPhone(user.getPhone());
                if (user.getAvatar() != null) old.setAvatar(user.getAvatar());
                return old;
            }
        }
        return null;
    }

    public boolean changePassword(Integer id, String oldPwd, String newPwd) {
        User user = findById(id);
        if (user != null && user.getPassword().equals(oldPwd)) {
            user.setPassword(newPwd);
            return true;
        }
        return false;
    }

    public User register(User user) {
        if (findByUsername(user.getUsername()) != null) return null;
        user.setId(idCounter.incrementAndGet());
        if (user.getRole() == null) user.setRole("teacher");
        if (user.getAvatar() == null) user.setAvatar("");
        userDB.add(user);
        return user;
    }
}
