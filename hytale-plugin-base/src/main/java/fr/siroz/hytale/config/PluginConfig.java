package fr.siroz.hytale.config;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class PluginConfig {

	public static final BuilderCodec<PluginConfig> CODEC = BuilderCodec.builder(PluginConfig.class, PluginConfig::new)
			.append(new KeyedCodec<>("MagnetEnabled", BuilderCodec.BOOLEAN),
					PluginConfig::setMagnetEnabled,
					PluginConfig::isMagnetEnabled).add()
			.append(new KeyedCodec<>("NotifyEnabled", BuilderCodec.BOOLEAN),
					PluginConfig::setNotifyEnabled,
					PluginConfig::isNotifyEnabled).add()
			.build();

	private boolean magnetEnabled = false;
	private boolean notifyEnabled = false;

	public boolean isMagnetEnabled() {
		return magnetEnabled;
	}

	public void setMagnetEnabled(boolean magnetEnabled) {
		this.magnetEnabled = magnetEnabled;
	}

	public boolean isNotifyEnabled() {
		return notifyEnabled;
	}

	public void setNotifyEnabled(boolean notifyEnabled) {
		this.notifyEnabled = notifyEnabled;
	}
}
