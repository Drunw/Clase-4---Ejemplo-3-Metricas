package rutas;

import io.micrometer.core.instrument.MeterRegistry;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.builder.RouteBuilder;

@ApplicationScoped
@RegisterForReflection
public class RutaMetricas extends RouteBuilder {
    @Inject
    MeterRegistry registry;

    @Override
    public void configure() throws Exception {


        from("direct:metricsCustom")
                .routeId("rutaMetricsCustom")
                .process(exchange -> {
                    StringBuilder sb = new StringBuilder();

                    registry.getMeters().forEach(meter -> {
                        sb.append(meter.getId().getName()).append(": ");
                        meter.measure().forEach(m -> {
                            sb.append(m.getStatistic()).append("=").append(m.getValue()).append(" ");
                        });
                        sb.append("\n");
                    });

                    exchange.getMessage().setBody(sb.toString());
                    exchange.getMessage().setHeader(exchange.CONTENT_TYPE, "text/plain");
                });
    }
}
