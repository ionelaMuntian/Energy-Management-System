package com.example.load_balancer_microservice.messaging;

import com.example.load_balancer_microservice.config.RabbitConfig;
import com.example.load_balancer_microservice.dto.DeviceMeasurement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * LoadBalancerListener este componenta responsabilă de distribuirea
 * mesajelor de telemetrie către replicile serviciului de monitorizare.
 *
 * Acest serviciu NU face load balancing HTTP, ci load balancing pe mesaje
 * (message-based load balancing) folosind RabbitMQ.
 */
@Component
public class LoadBalancerListener {

    private static final Logger log = LoggerFactory.getLogger(LoadBalancerListener.class);

    // RabbitTemplate este folosit pentru a publica mesaje către alte exchange-uri
    private final RabbitTemplate rabbit;

    // Numărul de replici ale serviciului de monitorizare
    private final int replicas;

    // Obiect MessageDigest folosit pentru hashing (MD5)
    private final MessageDigest digest;

    /**
     * Constructorul primește:
     * - RabbitTemplate pentru trimiterea mesajelor
     * - numărul de replici (din configurație / variabilă de mediu)
     *
     * Se inițializează algoritmul MD5 pentru hashing determinist.
     */
    public LoadBalancerListener(
            RabbitTemplate rabbit,
            @Value("${lb.replicas:2}") int replicas
    ) throws Exception {
        this.rabbit = rabbit;
        this.replicas = replicas;
        this.digest = MessageDigest.getInstance("MD5");
    }

    /**
     * Metodă apelată automat de Spring atunci când un mesaj
     * apare în coada de telemetrie brută (telemetry.raw.q).
     *
     * Această metodă:
     * 1. Primește măsurătoarea de la simulator
     * 2. Decide ce replică de monitorizare va procesa mesajul
     * 3. Redirecționează mesajul către coada corespunzătoare
     */
    @RabbitListener(queues = RabbitConfig.Q_RAW)
    public void onTelemetry(DeviceMeasurement m) {

        // Alegem replica în mod determinist pe baza deviceId
        int idx = pickReplica(m.deviceId());

        // Routing key-ul către care va fi trimis mesajul
        // Exemplu: ingest.replica.1, ingest.replica.2, etc.
        String rk = "ingest.replica." + idx;

        // Publicăm mesajul către exchange-ul de ingestie
        rabbit.convertAndSend(
                RabbitConfig.EXCHANGE_INGEST,
                rk,
                m
        );

        log.info(
                "[LB] device {} -> {} ({} replici)",
                m.deviceId(),
                rk,
                replicas
        );
    }

    /**
     * Metodă care implementează load balancing determinist.
     *
     * Algoritm:
     * 1. deviceId este transformat într-un string
     * 2. Se calculează hash-ul MD5
     * 3. Se extrage un număr întreg din hash
     * 4. Se face modulo cu numărul de replici
     *
     * Rezultat:
     * - același deviceId va ajunge ÎNTOTDEAUNA la aceeași replică
     * - distribuția este relativ uniformă
     */
    private int pickReplica(UUID deviceId) {

        // Calculăm hash-ul MD5 al deviceId-ului
        byte[] hash = digest.digest(
                deviceId.toString().getBytes(StandardCharsets.UTF_8)
        );

        // Construim un int din primii 4 bytes ai hash-ului
        int value = ((hash[0] & 0xff) << 24)
                | ((hash[1] & 0xff) << 16)
                | ((hash[2] & 0xff) << 8)
                | (hash[3] & 0xff);

        // Returnăm un index între 1 și numărul de replici
        return Math.abs(value % replicas) + 1;
    }
}
