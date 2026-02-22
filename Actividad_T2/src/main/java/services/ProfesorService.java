package services;

import database.HibernateUtil;
import model.GradeRow;
import model.Modulo;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class ProfesorService {

    /** Devuelve los módulos asignados al profesor (por id_usuario del login) */
    public List<Modulo> modulosDeProfesor(int userId) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {

            Integer idProfesor = s.createQuery("""
                    select p.id
                    from Profesor p
                    where p.usuario.id = :uid
                    """, Integer.class)
                    .setParameter("uid", userId)
                    .uniqueResult();

            if (idProfesor == null) return List.of();

            return s.createNativeQuery("""
                    SELECT m.*
                    FROM modulos m
                    JOIN profesores_modulos pm ON pm.id_modulo = m.id_modulo
                    WHERE pm.id_profesor = :pid
                    ORDER BY m.nombre
                    """, Modulo.class)
                    .setParameter("pid", idProfesor)
                    .getResultList();
        }
    }

    /** Carga alumnos matriculados en un módulo + nota (si existe) */
    public List<GradeRow> alumnosYNotasDeModulo(int idModulo) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {

            // Devuelve: id_alumno, alumno, modulo, nota (puede ser null)
            List<Object[]> rows = s.createNativeQuery("""
                    SELECT a.id_alumno,
                           a.nombre AS alumno,
                           m.nombre AS modulo,
                           n.nota AS nota
                    FROM alumnos a
                    JOIN alumnos_modulos am ON am.id_alumno = a.id_alumno
                    JOIN modulos m ON m.id_modulo = am.id_modulo
                    LEFT JOIN notas n 
                        ON n.id_alumno = a.id_alumno AND n.id_modulo = m.id_modulo
                    WHERE m.id_modulo = :mid
                    ORDER BY a.nombre
                    """)
                    .setParameter("mid", idModulo)
                    .getResultList();

            List<GradeRow> out = new ArrayList<>();
            for (Object[] r : rows) {
                Integer idAlumno = ((Number) r[0]).intValue();
                String alumno = (String) r[1];
                String modulo = (String) r[2];
                Double nota = (r[3] == null) ? null : ((Number) r[3]).doubleValue();
                out.add(new GradeRow(idAlumno, modulo, alumno, nota));
            }
            return out;
        }
    }

    /** Guarda notas: hace INSERT si no existe / UPDATE si existe */
    public void guardarNotas(int idModulo, List<GradeRow> filas) {
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();

            for (GradeRow row : filas) {
                if (row.getNota() == null) continue;

                // ¿Existe ya la nota?
                Number count = (Number) s.createNativeQuery("""
                        SELECT COUNT(*)
                        FROM notas
                        WHERE id_alumno = :aid AND id_modulo = :mid
                        """)
                        .setParameter("aid", row.getIdAlumno())
                        .setParameter("mid", idModulo)
                        .uniqueResult();

                if (count != null && count.intValue() > 0) {
                    // update
                    s.createNativeQuery("""
                            UPDATE notas
                            SET nota = :nota
                            WHERE id_alumno = :aid AND id_modulo = :mid
                            """)
                            .setParameter("nota", row.getNota())
                            .setParameter("aid", row.getIdAlumno())
                            .setParameter("mid", idModulo)
                            .executeUpdate();
                } else {
                    // insert
                    s.createNativeQuery("""
                            INSERT INTO notas (id_alumno, id_modulo, nota)
                            VALUES (:aid, :mid, :nota)
                            """)
                            .setParameter("aid", row.getIdAlumno())
                            .setParameter("mid", idModulo)
                            .setParameter("nota", row.getNota())
                            .executeUpdate();
                }
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}