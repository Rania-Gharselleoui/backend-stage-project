package com.example.springmicrotwo.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)


public class Occupation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    long id;

    String name;
    LocalDateTime dateDebut;
    LocalDateTime dateFin;

    @Enumerated(EnumType.STRING)
    TypeOccupation typeOccupation;

    // IDs distants venant de MS1 (pas de relation JPA ici)
    Long teacherId;

     Long studentId; // nullable selon type
    String studentEmail;
    String teacherEmail;

    @ManyToOne
    Salle salle;
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDateTime dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDateTime dateFin) {
        this.dateFin = dateFin;
    }

    public TypeOccupation getTypeOccupation() {
        return typeOccupation;
    }

    public void setTypeOccupation(TypeOccupation typeOccupation) {
        this.typeOccupation = typeOccupation;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Salle getSalle() {
        return salle;
    }

    public void setSalle(Salle salle) {
        this.salle = salle;
    }
    public String getTeacherEmail() {
        return teacherEmail;
    }
    public String getStudentEmail() {
        return studentEmail;
    }
    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }
    public void setTeacherEmail(String teacherEmail) {
        this.teacherEmail = teacherEmail;
    }






}
