package model;

public class GradeRow {
    private final Integer idAlumno;
    private final String modulo;
    private final String alumno;
    private Double nota;

    public GradeRow(Integer idAlumno, String modulo, String alumno, Double nota) {
        this.idAlumno = idAlumno;
        this.modulo = modulo;
        this.alumno = alumno;
        this.nota = nota;
    }

    public Integer getIdAlumno() { return idAlumno; }
    public String getModulo() { return modulo; }
    public String getAlumno() { return alumno; }
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }
}