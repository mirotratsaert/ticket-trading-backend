package be.ucll.ticket_trading_backend.controller;

import be.ucll.ticket_trading_backend.dto.CreateUserDto;
import be.ucll.ticket_trading_backend.model.User;
import be.ucll.ticket_trading_backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import be.ucll.ticket_trading_backend.dto.UserDto;


@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    //user registreren
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(@Valid @RequestBody CreateUserDto dto) {
        return userService.register(dto);
    }
}