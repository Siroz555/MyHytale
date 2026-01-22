package fr.siroz.hytale.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import javax.annotation.Nonnull;

@Deprecated
public final class ConfigManager {

	private final List<BiConsumer<Feature, Boolean>> listeners = new ArrayList<>();

	public void setEnabled() {
		//notifyListeners(feature, enabled);
	}

	public void addChangeListener(@Nonnull BiConsumer<Feature, Boolean> listener) {
		listeners.add(listener);
	}

	public void removeChangeListener(@Nonnull BiConsumer<Feature, Boolean> listener) {
		listeners.remove(listener);
	}

	private void notifyListeners(Feature feature, boolean enabled) {
		for (var listener : listeners) {
			try {
				listener.accept(feature, enabled);
			} catch (Throwable ignored) {
			}
		}
	}

	public enum Feature {
	}
}
