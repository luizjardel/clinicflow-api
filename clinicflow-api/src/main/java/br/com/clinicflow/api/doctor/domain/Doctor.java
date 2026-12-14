
package br.com.clinicflow.api.doctor.domain;

import br.com.clinicflow.api.specialty.domain.Specialty;
import br.com.clinicflow.api.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 30)
    private String crm;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false)
    private boolean active = true;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne
    @JoinColumn(name = "specialty_id", nullable = false)
    private Specialty specialty;

    public Doctor(String crm, String fullName, User user, Specialty specialty) {
        this.crm = crm;
        this.fullName = fullName;
        this.user = user;
        this.specialty = specialty;
        this.active = true;
    }

    public void desativar() {
        this.active = false;
    }

    public void reativar() {
        this.active = true;
    }
}
