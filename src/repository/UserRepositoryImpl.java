package repository;

import entity.User;
import util.ApplicationContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {

    protected final Connection connection = ApplicationContext.getInstance().getConnection();


    @Override
    public void saveUser(User user) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "insert into Users(username , password) values (? , ?)"
            );
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }



    @Override
    public boolean existsUsername(String username) {
        String query = "select count(*) from Users where username = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0;
            }
            return false;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String query = "select * from Users where username = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User(
                        rs.getLong("user_id"),
                        rs.getString("username"),
                        rs.getString("password")
                );
                return Optional.of(user);
            }
            return Optional.empty();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }







}
