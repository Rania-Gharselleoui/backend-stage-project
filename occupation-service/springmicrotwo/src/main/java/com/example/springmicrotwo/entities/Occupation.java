package com.example.springmicrotwo.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    // Plusieurs enseignants
    @ElementCollection
    @CollectionTable(
            name = "occupation_teacher_ids",
            joinColumns = @JoinColumn(name = "occupation_id")
    )
    @Column(name = "teacher_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    List<Long> teacherIds = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "occupation_teacher_emails",
            joinColumns = @JoinColumn(name = "occupation_id")
    )
    @Column(name = "teacher_email")
    @OnDelete(action = OnDeleteAction.CASCADE)
    List<String> teacherEmails = new ArrayList<>();

    // Plusieurs étudiants
    @ElementCollection
    @CollectionTable(
            name = "occupation_student_ids",
            joinColumns = @JoinColumn(name = "occupation_id")
    )
    @Column(name = "student_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    List<Long> studentIds = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "occupation_student_emails",
            joinColumns = @JoinColumn(name = "occupation_id")
    )
    @Column(name = "student_email")
    @OnDelete(action = OnDeleteAction.CASCADE)
    List<String> studentEmails = new ArrayList<>();


    @ManyToOne
    @JoinColumn(name = "salle_id")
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



    public Salle getSalle() {
        return salle;
    }

    public void setSalle(Salle salle) {
        this.salle = salle;
    }
    // Getters et Setters
    public List<Long> getTeacherIds() {
        return teacherIds;
    }

    public void setTeacherIds(List<Long> teacherIds) {
        this.teacherIds = teacherIds;
    }

    public List<String> getTeacherEmails() {
        return teacherEmails;
    }

    public void setTeacherEmails(List<String> teacherEmails) {
        this.teacherEmails = teacherEmails;
    }

    public List<Long> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(List<Long> studentIds) {
        this.studentIds = studentIds;
    }

    public List<String> getStudentEmails() {
        return studentEmails;
    }

    public void setStudentEmails(List<String> studentEmails) {
        this.studentEmails = studentEmails;
    }



    }







