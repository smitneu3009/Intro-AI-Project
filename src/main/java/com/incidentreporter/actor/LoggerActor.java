package com.incidentreporter.actor;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.*;

public class LoggerActor extends AbstractBehavior<LoggerActor.Command> {

    public interface Command {}

    public interface Response {}

    public static class LogIncident implements Command {
        public final String content;
        public final ActorRef<Response> replyTo;

        public LogIncident(String content, ActorRef<Response> replyTo) {
            this.content = content;
            this.replyTo = replyTo;
        }
    }

    public static class Acknowledgement implements Response {
        public final String message;

        public Acknowledgement(String message) {
            this.message = message;
        }
    }

    public static Behavior<Command> create() {
        return Behaviors.setup(LoggerActor::new);
    }

    private LoggerActor(ActorContext<Command> context) {
        super(context);
        context.getLog().info("📝 LoggerActor started");
    }

    @Override
    public Receive<Command> createReceive() {
        return newReceiveBuilder()
                .onMessage(LogIncident.class, this::onLogIncident)
                .build();
    }

    private Behavior<Command> onLogIncident(LogIncident msg) {
        getContext().getLog().info("📚 Logged Incident Info: {}", msg.content);
        msg.replyTo.tell(new Acknowledgement("🟢 Log + Response Complete"));
        return this;
    }
}
