
package br.com.clinicflow.api.specialty.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "specialties")
public class Specialty {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    public Specialty(String name, String description) {
        this.name = name;
        this.description = description;
        this.active = true;
    }

    public void desativar() {
        this.active = false;
    }

    public void reativar() {
        this.active = true;
    }
}
