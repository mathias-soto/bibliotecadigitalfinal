package com.biblioteca.libro_service.model; import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="libros") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Libro {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String titulo;
  @Column(nullable=false) private String categoria;
  @Column(nullable=false) private String autor;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private EstadoLibro estado;
}
