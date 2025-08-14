package com.example.TODOSIMPLE.models;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "tasks")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class Task {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(unique = true)
    private Long id;

    @ManyToOne // relacionamento com a tabela usuario
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;


    @Column(length = 200, nullable = false)
    @NotNull
    @NotEmpty
    @Size(min = 1, max = 200)
    private String description;


}
