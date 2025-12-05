package service;

import entity.User;
import repository.UserRepository;
import service.dto.LoginRequest;
import service.dto.RegistrationRequest;

import java.util.Optional;

public class AuthService {

    private final UserRepository repository;

    public AuthService(UserRepository userRepository) {
        this.repository = userRepository;
    }


    public boolean register(RegistrationRequest registrationRequest) {

        if (registrationRequest.username() == null || registrationRequest.username().isBlank()) {
            return false;
        }
        if (registrationRequest.password() == null || registrationRequest.password().isBlank()) {
            return false;
        }
        if (repository.existsUsername(registrationRequest.username())) {
            return false;
        }
        User user = new User(registrationRequest.username(), registrationRequest.password());
        repository.saveUser(user);
        return true;
    }


    public Optional<User> login(LoginRequest loginRequest) {
        if (loginRequest.username() == null || loginRequest.username().isBlank()) {
            return Optional.empty();
        }
        if (loginRequest.password() == null || loginRequest.password().isBlank()) {
            return Optional.empty();
        }
        Optional<User> userOptional = repository.findByUsername(loginRequest.username());
        if (userOptional.isEmpty()) {
            return Optional.empty();
        }
        User user = userOptional.get();
        if (!user.getPassword().equals(loginRequest.password())) {
            return Optional.empty();
        }

//        System.out.println("Logged in as " + loginRequest.username());
        return Optional.of(user);
    }


}
