package com.incidentreporter.actor;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.*;
import com.incidentreporter.model.Incident;
import com.incidentreporter.service.LLMService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LLMActor extends AbstractBehavior<LLMActor.Command> {

    public interface Command {}

    public static class AnalyzeIncident implements Command {
        public final Incident incident;
        public final ActorRef<LoggerActor.Command> logger;
        public final ActorRef<LoggerActor.Response> replyTo;

        public AnalyzeIncident(Incident incident, ActorRef<LoggerActor.Command> logger, ActorRef<LoggerActor.Response> replyTo) {
            this.incident = incident;
            this.logger = logger;
            this.replyTo = replyTo;
        }
    }

    private final LLMService llmService;
    private final Logger log = LoggerFactory.getLogger(LLMActor.class);

    public static Behavior<Command> create(LLMService llmService) {
        return Behaviors.setup(ctx -> new LLMActor(ctx, llmService));
    }

    private LLMActor(ActorContext<Command> context, LLMService llmService) {
        super(context);
        this.llmService = llmService;
        context.getLog().info("🧠 LLMActor with Spring AI started");
    }

    @Override
    public Receive<Command> createReceive() {
        return newReceiveBuilder()
                .onMessage(AnalyzeIncident.class, this::onAnalyzeIncident)
                .build();
    }

    private Behavior<Command> onAnalyzeIncident(AnalyzeIncident msg) {
        log.info("📩 Received incident for analysis: {}", msg.incident.getIncident());

        String input = msg.incident.getIncident();
        String result = llmService.analyzeIncident(input);

        String fullMessage = "Incident: " + input + " | AI Analysis: " + result;
        msg.logger.tell(new LoggerActor.LogIncident(fullMessage, msg.replyTo));

        return this;
    }
}
