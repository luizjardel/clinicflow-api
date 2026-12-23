
package br.com.clinicflow.api.receptionist.domain;

import br.com.clinicflow.api.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "receptionists")
public class Receptionist {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, unique = true, length = 20)
    private String phone;

    @Column(nullable = false)
    private boolean active = true;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    public Receptionist(String fullName, String phone, User user) {
        this.fullName = fullName;
        this.phone = phone;
        this.user = user;
        this.active = true;
    }

    public void desativar() {
        this.active = false;
    }

    public void reativar() {
        this.active = true;
    }
}
