package services;

import model.User;
import model.Usuario;

public class AuthService {

    private final UsuarioService usuarioService = new UsuarioService();

    public User login(String username, String password, String role) {
        Usuario u = usuarioService.login(username, password, role);
        if (u == null) return null;
        return new User(u.getId(), u.getUsuario(), u.getCargo().name());
    }
}
