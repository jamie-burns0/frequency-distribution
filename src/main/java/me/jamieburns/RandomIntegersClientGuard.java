package me.jamieburns;

import java.time.temporal.ChronoUnit;

import org.jboss.logging.Logger;

import io.smallrye.common.annotation.Identifier;
import io.smallrye.faulttolerance.api.Guard;
import io.smallrye.faulttolerance.api.TypedGuard;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.util.TypeLiteral;

@ApplicationScoped 
public class RandomIntegersClientGuard {

    private static final Logger LOG = Logger.getLogger(RandomIntegersClientGuard.class.getName());
    @Produces
    @Identifier("random-integers-client-guard")
    public final TypedGuard<Uni<RandomIntegersResponse>> guard = TypedGuard.create(new TypeLiteral<Uni<RandomIntegersResponse>>() {})
        .withRetry()
            // maxRetries is overridden at runtime through property
            // quarkus.fault-tolerance."random-integers-client-retry".retry.max-retries
            // in application.properties or on command line
            .maxRetries(2)
            .delay(3000, ChronoUnit.MILLIS)
            .done()
        .withFallback()
            .handler((Throwable t) -> {
                LOG.error("Unable to obtain random integers", t);
                return Uni.createFrom().item(
                    new RandomIntegersResponse(
                        false,
                        null,
                        getFallbackMessage(t)
                    )
                );
            })
            .done()
        .build(); 
    
    private final String getFallbackMessage(Throwable t) {
        Throwable current = t;
        while (current != null) {
            if (current instanceof java.net.ConnectException) {
                return "Unable to reach the random integers service";
            }
            current = current.getCause();
        }
        
        return "Unable to obtain random integers. [message=%s]".formatted(t.getMessage());
    }
}
