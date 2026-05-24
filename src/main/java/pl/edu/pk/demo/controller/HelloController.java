package pl.edu.pk.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello, World!";
    }

    @GetMapping("/hello/{name}")
    public String helloName(@PathVariable String name) {
        return "Hello, " + name + "!";
    }

    @GetMapping("/greet")
    public String greet(@RequestParam String name) {
        return "Witaj, " + name + "!";
    }

    @GetMapping("/info")
    public Map<String, String> info() {
        Map<String, String> infoData = new HashMap<>();
        infoData.put("autor", "Paweł Kosiński");
        infoData.put("framework", "Spring Boot");
        infoData.put("wersja aplikacji", "1.0.0");

        return infoData;
    }
}