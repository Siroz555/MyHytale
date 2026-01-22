package fr.siroz.hytale.metrics;

import com.hypixel.hytale.metrics.metric.HistoricMetric;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.prometheus.metrics.model.registry.MultiCollector;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

public class HytaleMetricsCollector implements MultiCollector {

	private static final double PRECISION = 1000;

	private final List<MetricSnapshot> snapshots;

	public HytaleMetricsCollector() {
		this.snapshots = new ArrayList<>();
	}

	@Override
	public MetricSnapshots collect() {
		Universe universe = Universe.get();
		if (universe == null) return MetricSnapshots.of();

		Map<String, World> worlds = universe.getWorlds();
		if (worlds.isEmpty()) return MetricSnapshots.of();

		long startTime = System.nanoTime();
		// Clear mieux que setup une List
		snapshots.clear();

		snapshots.add(collectPlayerMetrics(worlds));
		snapshots.add(collectActiveChunksMetrics(worlds));
		snapshots.addAll(collectChunkCounterMetrics(worlds));
		snapshots.add(collectEntityMetrics(worlds));
		snapshots.addAll(collectPerformanceMetrics(worlds));

		long elapsedNanos = System.nanoTime() - startTime;
		snapshots.add(GaugeSnapshot.builder()
				.name("hytale_metrics_collector_time_ms")
				.help("Time taken by the Hytale metrics collector in ms")
				.dataPoint(GaugeSnapshot.GaugeDataPointSnapshot.builder()
						.value(elapsedNanos / 1_000_000D)
						.build())
				.build());

		return new MetricSnapshots(snapshots);
	}

	private GaugeSnapshot collectPlayerMetrics(@Nonnull Map<String, World> worlds) {
		GaugeSnapshot.Builder builder = GaugeSnapshot.builder()
				.name("hytale_players_online")
				.help("Number of players currently online per world");

		for (World world : worlds.values()) {
			if (world == null) continue;

			String worldName = world.getName();
			int playerCound = world.getPlayerCount();

			builder.dataPoint(GaugeSnapshot.GaugeDataPointSnapshot.builder()
					.labels(Labels.of("world", worldName))
					.value(playerCound)
					.build());
		}

		return builder.build();
	}

	private GaugeSnapshot collectActiveChunksMetrics(@Nonnull Map<String, World> worlds) {
		GaugeSnapshot.Builder builder = GaugeSnapshot.builder()
				.name("hytale_chunks_active")
				.help("Number of currently loaded chunks per world");

		for (World world : worlds.values()) {
			if (world == null) continue;

			String worldName = world.getName();
			int loadedChunksCount = world.getChunkStore().getLoadedChunksCount();

			builder.dataPoint(GaugeSnapshot.GaugeDataPointSnapshot.builder()
					.labels(Labels.of("world", worldName))
					.value(loadedChunksCount)
					.build());
		}

		return builder.build();
	}

	private List<CounterSnapshot> collectChunkCounterMetrics(@Nonnull Map<String, World> worlds) {
		CounterSnapshot.Builder loadedTotalBuilder = CounterSnapshot.builder()
				.name("hytale_chunks_loaded")
				.help("Total number of chunks loaded or generated");
		CounterSnapshot.Builder loadedDiskBuilder = CounterSnapshot.builder()
				.name("hytale_chunks_loaded_disk")
				.help("Total number of chunks loaded from disk");
		CounterSnapshot.Builder generatedBuilder = CounterSnapshot.builder()
				.name("hytale_chunks_generated")
				.help("Total number of newly generated chunks");

		for (World world : worlds.values()) {
			if (world == null) continue;

			String worldName = world.getName();
			ChunkStore chunkStore = world.getChunkStore();

			int totalGeneratedChunks = chunkStore.getTotalGeneratedChunksCount();
			int totalLoadedFromDisk = chunkStore.getTotalLoadedChunksCount();
			int totalLoaded = totalLoadedFromDisk + totalGeneratedChunks;

			loadedTotalBuilder.dataPoint(CounterSnapshot.CounterDataPointSnapshot.builder()
					.labels(Labels.of("world", worldName))
					.value(totalLoaded)
					.build());

			loadedDiskBuilder.dataPoint(CounterSnapshot.CounterDataPointSnapshot.builder()
					.labels(Labels.of("world", worldName))
					.value(totalLoadedFromDisk)
					.build());

			generatedBuilder.dataPoint(CounterSnapshot.CounterDataPointSnapshot.builder()
					.labels(Labels.of("world", worldName))
					.value(totalGeneratedChunks)
					.build());
		}

		return List.of(loadedTotalBuilder.build(), loadedDiskBuilder.build(), generatedBuilder.build());
	}

	private GaugeSnapshot collectEntityMetrics(@Nonnull Map<String, World> worlds) {
		GaugeSnapshot.Builder builder = GaugeSnapshot.builder()
				.name("hytale_entities_active")
				.help("Number of currently loaded entities per world");

		// SIROZ-NOTE: ici entity != player
		//  Voir si les catégorisé par type (NPC, Monster, ..)

		for (World world : worlds.values()) {
			if (world == null) continue;

			EntityStore entityStore = world.getEntityStore();
			if (entityStore.getStore() == null) continue;

			String worldName = world.getName();
			int entityCount = entityStore.getStore().getEntityCount();

			builder.dataPoint(GaugeSnapshot.GaugeDataPointSnapshot.builder()
					.labels(Labels.of("world", worldName))
					.value(entityCount)
					.build());
		}

		return builder.build();
	}

	private List<GaugeSnapshot> collectPerformanceMetrics(@Nonnull Map<String, World> worlds) {
		GaugeSnapshot.Builder avgBuilder = GaugeSnapshot.builder()
				.name("hytale_world_tps_avg")
				.help("Measured average TPS derived from recent ticks per world in the given period");
		GaugeSnapshot.Builder minBuilder = GaugeSnapshot.builder()
				.name("hytale_world_tps_min")
				.help("Measured minimum TPS derived from recent ticks per world in the given period");
		GaugeSnapshot.Builder maxBuilder = GaugeSnapshot.builder()
				.name("hytale_world_tps_max")
				.help("Measured maximum TPS derived from recent ticks per world in the given period");
		GaugeSnapshot.Builder targetBuilder = GaugeSnapshot.builder()
				.name("hytale_world_tps_target")
				.help("Configured TPS target per world");

		for (World world : worlds.values()) {
			if (world == null) continue;

			String worldName = world.getName();
			HistoricMetric metrics = world.getBufferedTickLengthMetricSet();
			long tickStepNanos = world.getTickStepNanos();
			long[] periodsNanos = metrics.getPeriodsNanos();

			for (int i = 0; i < periodsNanos.length; i++) {
				String periodSeconds = String.valueOf(periodsNanos[i] / 1_000_000_000L);
				Labels labels = Labels.of("world", worldName, "period", periodSeconds);

				double avg = tpsFromDelta(metrics.getAverage(i), tickStepNanos);
				double min = tpsFromDelta(metrics.calculateMin(i), tickStepNanos);
				double max = tpsFromDelta(metrics.calculateMax(i), tickStepNanos);

				if (Double.isFinite(avg) && avg > 0) {
					avgBuilder.dataPoint(GaugeSnapshot.GaugeDataPointSnapshot.builder()
							.labels(labels)
							.value(avg)
							.build());
				}

				if (Double.isFinite(min) && min > 0) {
					minBuilder.dataPoint(GaugeSnapshot.GaugeDataPointSnapshot.builder()
							.labels(labels)
							.value(min)
							.build());
				}

				if (Double.isFinite(max) && max > 0) {
					maxBuilder.dataPoint(GaugeSnapshot.GaugeDataPointSnapshot.builder()
							.labels(labels)
							.value(max)
							.build());
				}
			}

			int targetTps = world.getTps();
			if (targetTps > 0) {
				targetBuilder.dataPoint(GaugeSnapshot.GaugeDataPointSnapshot.builder()
						.labels(Labels.of("world", worldName))
						.value(targetTps)
						.build());
			}
		}

		return List.of(avgBuilder.build(), minBuilder.build(), maxBuilder.build(), targetBuilder.build());
	}

	private double tpsFromDelta(long delta, long min) {
		long adjustedDelta = delta;
		if (adjustedDelta < min) adjustedDelta = min;
		return Math.round(((1.0d / adjustedDelta) * 1_000_000_000L) * PRECISION) / PRECISION;
	}

	private double tpsFromDelta(double delta, long min) {
		double adjustedDelta = delta;
		if (adjustedDelta < min) adjustedDelta = min;
		return Math.round(((1.0d / adjustedDelta) * 1_000_000_000L) * PRECISION) / PRECISION;
	}
}
