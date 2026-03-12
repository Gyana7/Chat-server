package com.vis.Nio_Core_ChatServer.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@Table(name = "message")
@AllArgsConstructor
@NoArgsConstructor
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long messageId;
    @Column(name = "message",nullable = false)
    private String message;

    @ManyToOne
    @JoinColumn(name = "userto")
    private User userTo;

    @ManyToOne
    @JoinColumn(name = "userfrom")
    private User userFrom;

    @Column(name = "sendat")

    private LocalDateTime sendAt;
    @Column(name = "reciveat")
    private LocalDateTime reciveAt;

    @Column(name = "delivered")
    private boolean delivered;
}
