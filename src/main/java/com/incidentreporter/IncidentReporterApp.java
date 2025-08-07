package com.incidentreporter.main;

import akka.actor.typed.ActorRef;
import akka.actor.typed.ActorSystem;
import com.incidentreporter.actor.LLMActor;
import com.incidentreporter.actor.LoggerActor;
import com.incidentreporter.actor.RoutingActor;
import com.incidentreporter.model.Incident;
import com.incidentreporter.service.LLMService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import jakarta.annotation.PostConstruct;

@SpringBootApplication(scanBasePackages = "com.incidentreporter")
public class IncidentReporterApp {

    private static LLMService llmService;

    public static void main(String[] args) {
        ApplicationContext springContext = SpringApplication.run(IncidentReporterApp.class, args);

        // Store service to pass to Akka
        llmService = springContext.getBean(LLMService.class);

        // Start Akka system in non-blocking way
        startAkkaCluster();
    }

    private static void startAkkaCluster() {
        ActorSystem<Void> system = ActorSystem.create(Guardian.create(llmService), "IncidentSystem");
    }

    // Guardian Behavior for Akka system
    public static class Guardian {
        public static akka.actor.typed.Behavior<Void> create(LLMService llmService) {
            return akka.actor.typed.javadsl.Behaviors.setup(context -> {
                ActorRef<LoggerActor.Command> loggerActor =
                        context.spawn(LoggerActor.create(), "LoggerActor");

                ActorRef<LLMActor.Command> llmActor =
                        context.spawn(LLMActor.create(llmService), "LLMActor");

                ActorRef<RoutingActor.Command> routingActor =
                        context.spawn(RoutingActor.create(llmActor, loggerActor), "RoutingActor");

                // Optional: trigger test message
//                routingActor.tell(new RoutingActor.RouteIncident(
//                        new Incident("My PC crashing", "Notifications", "High", "Check hardware")
//                ));

                return akka.actor.typed.javadsl.Behaviors.empty();
            });
        }
    }
}
