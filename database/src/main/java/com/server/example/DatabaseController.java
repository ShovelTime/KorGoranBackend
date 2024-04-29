package com.server.example;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(path="/database")
public class DatabaseController {
    @Autowired
    private UserRepository repo;

    @PostMapping(path="/add")
    public @ResponseBody String addNewUser(@RequestParam String name) {
        User u = new User();
        u.setName(name);
        repo.save(u);
        return "Saved " + name;
    }

    @GetMapping(path="/all")
    public @ResponseBody Iterable<User> getAllUsers(){
        return repo.findAll();
    }
}
