package model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id;

    @Column(name = "usuario", nullable = false, unique = true, length = 50)
    private String usuario;

    @Column(name = "contrasena", nullable = false, length = 100)
    private String contrasena;

    // MySQL: ENUM('PROFESOR','ALUMNO')
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "cargo", nullable = false)
    private Cargo cargo;

    // Relación 1-1 inversa (opcional) con Profesor/Alumno
    @OneToOne(mappedBy = "usuario", fetch = FetchType.LAZY)
    private Profesor profesor;

    @OneToOne(mappedBy = "usuario", fetch = FetchType.LAZY)
    private Alumno alumno;

    public Usuario() {}

    public Integer getId() { return id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public Cargo getCargo() { return cargo; }
    public void setCargo(Cargo cargo) { this.cargo = cargo; }

    public Profesor getProfesor() { return profesor; }
    public Alumno getAlumno() { return alumno; }
}