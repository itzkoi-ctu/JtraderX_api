package com.JTraderX.model;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.Collection;
import java.util.HashSet;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ToString.Exclude
    @JsonBackReference
    @ManyToMany(mappedBy = "roles")
    @JsonIgnore
    private Collection<User> users= new HashSet<>();

    public Role(String s){
        name= s;
    }

}
