package com.meratodo.user_service.model;


import com.meratodo.user_service.enums.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class User   {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String avatarUrl;

    //    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

//    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
//    private Set<Project> ownedProjects;
//
//    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
//    private Set<TeamMembership> teamMemberships;
//
//    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
//    private Set<TaskAssignment> taskAssignments;

    // Removed direct relations; use IDs for decoupling
//    @ElementCollection
//    private Set<Long> ownedProjectIds = new HashSet<>(); // IDs of owned projects (fetch details from ProjectService)
//
//    @ElementCollection
//    private Set<Long> teamMembershipIds = new HashSet<>(); // IDs from TeamService
//
//    @ElementCollection
//    private Set<Long> taskAssignmentIds = new HashSet<>(); // IDs from TaskService

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();


    private String resetToken;

    private Long resetTokenExpiry;

    private boolean emailVarified = false;
    private boolean twoStepVerificationEnabled = false;
    private String otpSecret;
    private int failedLoginAttempts = 0;
    private Long lockedUntil;


//    @Override
//    public Collection<? extends GrantedAuthority> getAuthorities() {
//        return List.of(new SimpleGrantedAuthority("ROLE_" +  getRole().toString()));
////    }
//
//    @Override
//    public String getUsername() {
//        return email;
//    }

}
