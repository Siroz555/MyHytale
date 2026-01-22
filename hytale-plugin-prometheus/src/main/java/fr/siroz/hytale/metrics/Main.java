package fr.siroz.hytale.metrics;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;
import io.prometheus.metrics.exporter.httpserver.HTTPServer;
import io.prometheus.metrics.instrumentation.jvm.JvmMetrics;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import java.io.IOException;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class Main extends JavaPlugin {

	public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

	private final Config<PrometheusConfig> config;

	@Nullable
	private HTTPServer server;

	public Main(@Nonnull JavaPluginInit init) {
		super(init);
		this.config = this.withConfig("PrometheusConfig", PrometheusConfig.CODEC);
	}

	@Override
	protected void setup() {
		super.setup();
		LOGGER.atInfo().log("Loading HytalePluginMetrics (v%s)..", this.getManifest().getVersion().toString());
		// Load config
		config.save();
		// Check, même si c'est useless car il peut être désactivé dans la config du serveur
		if (!config.get().isEnabled()) {
			LOGGER.atInfo().log("Prometheus metrics plugin disabled");
			return;
		}

		LOGGER.atInfo().log("Starting up Prometheus Exporter server and metrics collection...");

		PrometheusRegistry registry = new PrometheusRegistry();
		// Register built-in JVM metrics from Prometheus
		JvmMetrics.builder().register(registry);
		// Register Hytale metrics collector
		registry.register(new HytaleMetricsCollector());
		// Build and start the HTTPServer raw metrics
		try {
			server = HTTPServer.builder().port(config.get().getPort()).buildAndStart();
		} catch (IOException ex) {
			LOGGER.atSevere().withCause(ex).log("Unable to start HTTPServer");
		}

		if (server != null) {
			LOGGER.atInfo().log("HTTPServer listening on http://localhost:"  + server.getPort() + "/metrics");
		}
	}

	@Override
	protected void shutdown() {
		if (server != null) {
			server.stop();
		}
	}
}
