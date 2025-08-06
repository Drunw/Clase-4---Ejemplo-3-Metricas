package rutas;

import config.LoggerAuditoria;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.UUID;


@RegisterForReflection
@ApplicationScoped
public class RutaInicial extends RouteBuilder {
    @Inject
    LoggerAuditoria loggerAuditoria;
    @Override
    public void configure() throws Exception {

        from("direct:rutaInicial")
                .routeId("flujoPrincipal")
                .process(exchange -> {
                    exchange.removeProperty(LoggerAuditoria.PROPIEDAD_TRANSACCION);
                    exchange.setProperty(LoggerAuditoria.PROPIEDAD_TRANSACCION, UUID.randomUUID());
                })
                .bean(loggerAuditoria,LoggerAuditoria.LOG_PETICION_ENTRADA)
                .transform(simple("NUEVO BODY."))
                .setProperty(LoggerAuditoria.PROPIEDAD_MENSAJE,simple("El body procesado es: ${body}"))
                .bean(loggerAuditoria,LoggerAuditoria.LOG_SIMPLE)
               // .bean(loggerAuditoria,LoggerAuditoria.LOG_ERROR)
                .bean(loggerAuditoria, LoggerAuditoria.LOG_PETICION_SALIDA)
                .end();
    }
}
