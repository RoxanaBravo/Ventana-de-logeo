package services;

import database.HibernateUtil;
import model.Cargo;
import model.Usuario;
import org.hibernate.Session;

public class UsuarioService {

    public Usuario login(String usuario, String contrasena, String cargo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("""
                    FROM Usuario
                    WHERE usuario = :u AND contrasena = :p AND cargo = :c
                    """, Usuario.class)
                    .setParameter("u", usuario)
                    .setParameter("p", contrasena)
                    .setParameter("c", Cargo.valueOf(cargo)) // "PROFESOR" / "ALUMNO"
                    .uniqueResult();
        }
    }
}