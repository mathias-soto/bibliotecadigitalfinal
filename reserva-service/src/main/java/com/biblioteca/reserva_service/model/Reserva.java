package com.biblioteca.reserva_service.model; import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="reservas") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reserva { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; private Long idUsuario; private Long idLibro; private LocalDate fechaReserva; private LocalDate fechaExpiracion; @Enumerated(EnumType.STRING) private EstadoReserva estado; }
