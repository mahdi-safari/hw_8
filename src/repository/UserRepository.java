package repository;

import entity.User;

import java.util.Optional;

public interface UserRepository {

    void saveUser(User user);

    boolean existsUsername(String username);


    Optional<User> findByUsername(String username);




}
