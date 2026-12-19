package vti.dtn.authservice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Trang dang nhap tuy bien (templates/login.html): nut GitHub + form tai khoan demo.
 * Tra ve ten view "login" -> Thymeleaf render templates/login.html.
 * Can dependency spring-boot-starter-thymeleaf, neu khong Spring se forward lai /login -> loi "Circular view path".
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    String login() {
        return "login";
    }
}
