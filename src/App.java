import repository.UserRepository;
import repository.UserRepositoryImpl;
import service.AuthService;
import ui.AuthMenu;
import util.ApplicationContext;

import java.sql.SQLException;

public class App {
    public static void main(String[] args) throws SQLException {

        ApplicationContext ctx = ApplicationContext.getInstance();


        UserRepository userRepository = new UserRepositoryImpl();
        AuthService authService = new AuthService(userRepository);
        AuthMenu authMenu = new AuthMenu(authService);
        authMenu.start();


        ctx.getConnection().close();

    }
}