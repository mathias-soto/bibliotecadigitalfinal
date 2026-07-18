package com.biblioteca.usuario_service.model;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="usuarios") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Usuario {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String nombre;
  @Column(nullable=false,unique=true) private String email;
  private String telefono; private String direccion;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private Rol rol;
  @Column(nullable=false) private boolean activo;
}
