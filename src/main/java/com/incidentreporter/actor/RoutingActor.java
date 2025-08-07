package com.incidentreporter.actor;

import akka.actor.typed.*;
import akka.actor.typed.javadsl.*;
import com.incidentreporter.model.Incident;

public class RoutingActor extends AbstractBehavior<RoutingActor.Command> {

    public interface Command {}

    public static class RouteIncident implements Command {
        public final Incident incident;

        public RouteIncident(Incident incident) {
            this.incident = incident;
        }
    }

    public static class WrappedLoggerResponse implements Command {
        public final LoggerActor.Response response;

        public WrappedLoggerResponse(LoggerActor.Response response) {
            this.response = response;
        }
    }

    private final ActorRef<LLMActor.Command> llmActor;
    private final ActorRef<LoggerActor.Command> loggerActor;

    public static Behavior<Command> create(ActorRef<LLMActor.Command> llmActor,
                                           ActorRef<LoggerActor.Command> loggerActor) {
        return Behaviors.setup(ctx -> new RoutingActor(ctx, llmActor, loggerActor));
    }

    private RoutingActor(ActorContext<Command> context,
                         ActorRef<LLMActor.Command> llmActor,
                         ActorRef<LoggerActor.Command> loggerActor) {
        super(context);
        this.llmActor = llmActor;
        this.loggerActor = loggerActor;
        context.getLog().info("✅ RoutingActor started");
    }

    @Override
    public Receive<Command> createReceive() {
        return newReceiveBuilder()
                .onMessage(RouteIncident.class, this::onRouteIncident)
                .onMessage(WrappedLoggerResponse.class, this::onLoggerResponse)
                .build();
    }

    private Behavior<Command> onRouteIncident(RouteIncident msg) {
        getContext().getLog().info("📦 RoutingActor received incident: {}", msg.incident.getIncident());

        ActorRef<LoggerActor.Response> responseAdapter =
                getContext().messageAdapter(LoggerActor.Response.class, WrappedLoggerResponse::new);

        llmActor.tell(new LLMActor.AnalyzeIncident(msg.incident, loggerActor, responseAdapter));
        return this;
    }

    private Behavior<Command> onLoggerResponse(WrappedLoggerResponse msg) {
        if (msg.response instanceof LoggerActor.Acknowledgement ack) {
            getContext().getLog().info("📬 Final Acknowledgement: {}", ack.message);
        }
        return this;
    }
}
