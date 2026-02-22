package services;

import database.HibernateUtil;
import model.Modulo;
import model.GradeRow;
import org.hibernate.Session;

import java.util.ArrayList;
import java.util.List;

public class AlumnoService {

    /** Devuelve módulos matriculados por el alumno (a partir del id_usuario del login) */
    public List<Modulo> modulosDeAlumno(int userId) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {

            Integer idAlumno = s.createQuery("""
                    select a.id
                    from Alumno a
                    where a.usuario.id = :uid
                    """, Integer.class)
                    .setParameter("uid", userId)
                    .uniqueResult();

            if (idAlumno == null) return List.of();

            return s.createNativeQuery("""
                    SELECT m.*
                    FROM modulos m
                    JOIN alumnos_modulos am ON am.id_modulo = m.id_modulo
                    WHERE am.id_alumno = :aid
                    ORDER BY m.nombre
                    """, Modulo.class)
                    .setParameter("aid", idAlumno)
                    .getResultList();
        }
    }

    /** Notas del alumno para un módulo concreto */
    public List<GradeRow> notasDeAlumnoEnModulo(int userId, int idModulo) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {

            Integer idAlumno = s.createQuery("""
                    select a.id
                    from Alumno a
                    where a.usuario.id = :uid
                    """, Integer.class)
                    .setParameter("uid", userId)
                    .uniqueResult();

            if (idAlumno == null) return List.of();

            List<Object[]> rows = s.createNativeQuery("""
                    SELECT m.nombre AS modulo,
                           n.nota AS nota
                    FROM modulos m
                    JOIN alumnos_modulos am ON am.id_modulo = m.id_modulo
                    LEFT JOIN notas n 
                        ON n.id_modulo = m.id_modulo AND n.id_alumno = am.id_alumno
                    WHERE am.id_alumno = :aid AND m.id_modulo = :mid
                    ORDER BY m.nombre
                    """)
                    .setParameter("aid", idAlumno)
                    .setParameter("mid", idModulo)
                    .getResultList();

            List<GradeRow> out = new ArrayList<>();
            for (Object[] r : rows) {
                String modulo = (String) r[0];
                Double nota = (r[1] == null) ? null : ((Number) r[1]).doubleValue();
                // En alumno, la tabla solo tiene MODULO y NOTA
                out.add(new GradeRow(idAlumno, modulo, "", nota));
            }
            return out;
        }
    }

    /** Todas las notas del alumno (todas sus asignaturas) */
    public List<GradeRow> todasLasNotasDeAlumno(int userId) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {

            Integer idAlumno = s.createQuery("""
                    select a.id
                    from Alumno a
                    where a.usuario.id = :uid
                    """, Integer.class)
                    .setParameter("uid", userId)
                    .uniqueResult();

            if (idAlumno == null) return List.of();

            List<Object[]> rows = s.createNativeQuery("""
                    SELECT m.nombre AS modulo,
                           n.nota AS nota
                    FROM modulos m
                    JOIN alumnos_modulos am ON am.id_modulo = m.id_modulo
                    LEFT JOIN notas n 
                        ON n.id_modulo = m.id_modulo AND n.id_alumno = am.id_alumno
                    WHERE am.id_alumno = :aid
                    ORDER BY m.nombre
                    """)
                    .setParameter("aid", idAlumno)
                    .getResultList();

            List<GradeRow> out = new ArrayList<>();
            for (Object[] r : rows) {
                String modulo = (String) r[0];
                Double nota = (r[1] == null) ? null : ((Number) r[1]).doubleValue();
                out.add(new GradeRow(idAlumno, modulo, "", nota));
            }
            return out;
        }
    }
}