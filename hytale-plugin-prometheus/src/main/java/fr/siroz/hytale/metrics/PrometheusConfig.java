package fr.siroz.hytale.metrics;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class PrometheusConfig {

	public static final BuilderCodec<PrometheusConfig> CODEC = BuilderCodec.builder(PrometheusConfig.class, PrometheusConfig::new)
			.append(new KeyedCodec<>("Enabled", Codec.BOOLEAN),
					(config, value) -> config.enabled = value,
					config -> config.enabled).add()
			.append(new KeyedCodec<>("Port", Codec.INTEGER),
					(config, value) -> config.port = value,
					config -> config.port).add()
			.build();

	private boolean enabled = false;
	private int port = 9400;

	public boolean isEnabled() {
		return enabled;
	}

	public int getPort() {
		return port;
	}
}
